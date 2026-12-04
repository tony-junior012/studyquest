package studyquest.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;
import studyquest.controller.repositorio.GerenciadorTransacao;
import studyquest.util.Conexao;

/**
 * Transação JDBC sobre a conexão única do Singleton Conexao. Como todos os
 * DAOs usam essa mesma conexão, as gravações feitas dentro de
 * {@link #executar(Supplier)} são confirmadas ou desfeitas juntas.
 */
public class TransacaoJDBC implements GerenciadorTransacao {

    @Override
    public <T> T executar(Supplier<T> operacao) {
        Connection conexao = Conexao.getInstancia().getConexao();
        // Bloqueia a conexão compartilhada para que outra thread não grave no meio da transação.
        synchronized (conexao) {
            boolean iniciouAqui;
            try {
                iniciouAqui = conexao.getAutoCommit();
                if (iniciouAqui) {
                    conexao.setAutoCommit(false);
                }
            } catch (SQLException e) {
                throw PersistenciaException.de("iniciar a transação", null, e);
            }
            if (!iniciouAqui) {
                return operacao.get(); // Já existe transação externa: apenas participa dela.
            }
            try {
                T resultado = operacao.get();
                conexao.commit();
                return resultado;
            } catch (SQLException e) {
                desfazer(conexao, e);
                throw PersistenciaException.de("confirmar a transação", null, e);
            } catch (RuntimeException e) {
                desfazer(conexao, e);
                throw e;
            } finally {
                try {
                    conexao.setAutoCommit(true);
                } catch (SQLException e) {
                    // A conexão provavelmente caiu; a próxima chamada a getConexao reabre.
                    System.err.println("[TransacaoJDBC] Falha ao restaurar auto-commit: " + e.getMessage());
                }
            }
        }
    }

    /** Desfaz a transação sem esconder o erro original. */
    private static void desfazer(Connection conexao, Exception erroOriginal) {
        try {
            conexao.rollback();
        } catch (SQLException falhaRollback) {
            erroOriginal.addSuppressed(falhaRollback);
        }
    }
}
