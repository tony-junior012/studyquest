package studyquest.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import studyquest.controller.repositorio.SessaoFocoRepositorio;
import studyquest.model.SessaoFoco;
import studyquest.model.Tarefa;
import studyquest.util.Conexao;

/**
 * Acesso à tabela {@code sessao_foco} via JDBC. A tarefa da sessão é gravada
 * como tarefa_id e reconstruída com JOIN ao consultar. O marcador
 * recompensa_aplicada é persistido para o XP não ser concedido de novo.
 */
public class SessaoFocoDAO implements SessaoFocoRepositorio {

    private static final String SELECT_BASE =
            "SELECT s.id AS s_id, s.data_hora_inicio AS s_inicio, s.duracao_minutos AS s_duracao, "
            + "s.recompensa_aplicada AS s_recompensa, " + TarefaDAO.COLUNAS_TAREFA
            + " FROM sessao_foco s JOIN tarefa t ON t.id = s.tarefa_id" + TarefaDAO.JUNCAO_DISCIPLINA;

    private static final String SQL_INSERIR =
            "INSERT INTO sessao_foco (tarefa_id, data_hora_inicio, duracao_minutos, recompensa_aplicada) "
            + "VALUES (?, ?, ?, ?)";
    private static final String SQL_LISTAR_POR_TAREFA =
            SELECT_BASE + " WHERE s.tarefa_id = ? ORDER BY s.data_hora_inicio";
    // Intervalo semiaberto [inicio, fim): uma sessão não aparece em dois períodos vizinhos.
    private static final String SQL_LISTAR_POR_PERIODO =
            SELECT_BASE + " WHERE s.data_hora_inicio >= ? AND s.data_hora_inicio < ? ORDER BY s.data_hora_inicio";

    private static final String SQL_LISTAR_POR_USUARIO_E_PERIODO =
            SELECT_BASE + " WHERE t.usuario_id = ? AND s.data_hora_inicio >= ? AND s.data_hora_inicio < ?"
            + " ORDER BY s.data_hora_inicio DESC";

    @Override
    public int inserir(SessaoFoco sessao) {
        Integer tarefaId = sessao.getTarefa().getId();
        if (tarefaId == null) {
            throw new PersistenciaException("A tarefa da sessão ainda não foi gravada.");
        }
        try (PreparedStatement ps = conexao().prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, tarefaId);
            ps.setObject(2, sessao.getDataHoraInicio());
            ps.setInt(3, sessao.getDuracaoMinutos());
            ps.setBoolean(4, sessao.recompensaFoiAplicada());
            ps.executeUpdate();
            int id = ChavesGeradas.obter(ps);
            sessao.setId(id);
            return id;
        } catch (SQLException e) {
            throw PersistenciaException.de("registrar a sessão de foco", null, e);
        }
    }

    @Override
    public List<SessaoFoco> listarPorTarefa(int tarefaId) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_LISTAR_POR_TAREFA)) {
            ps.setInt(1, tarefaId);
            return mapearTodas(ps);
        } catch (SQLException e) {
            throw PersistenciaException.de("listar as sessões da tarefa", null, e);
        }
    }

    /**
     * @param inicio início do período (inclusivo)
     * @param fim    fim do período (exclusivo)
     */
    @Override
    public List<SessaoFoco> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new IllegalArgumentException("Período inválido: informe início e fim, com fim após o início.");
        }
        try (PreparedStatement ps = conexao().prepareStatement(SQL_LISTAR_POR_PERIODO)) {
            ps.setObject(1, inicio);
            ps.setObject(2, fim);
            return mapearTodas(ps);
        } catch (SQLException e) {
            throw PersistenciaException.de("listar as sessões do período", null, e);
        }
    }

    @Override
    public List<SessaoFoco> listarPorUsuarioEPeriodo(int usuarioId, LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new IllegalArgumentException("Período inválido: informe início e fim, com fim após o início.");
        }
        try (PreparedStatement ps = conexao().prepareStatement(SQL_LISTAR_POR_USUARIO_E_PERIODO)) {
            ps.setInt(1, usuarioId);
            ps.setObject(2, inicio);
            ps.setObject(3, fim);
            return mapearTodas(ps);
        } catch (SQLException e) {
            throw PersistenciaException.de("listar as sessões de foco", null, e);
        }
    }

    private static List<SessaoFoco> mapearTodas(PreparedStatement ps) throws SQLException {
        List<SessaoFoco> sessoes = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Tarefa tarefa = TarefaDAO.mapear(rs);
                sessoes.add(SessaoFoco.restaurar(
                        rs.getInt("s_id"),
                        rs.getObject("s_inicio", LocalDateTime.class),
                        rs.getInt("s_duracao"),
                        tarefa,
                        rs.getBoolean("s_recompensa")));
            }
        }
        return sessoes;
    }

    private static Connection conexao() {
        return Conexao.getInstancia().getConexao();
    }
}
