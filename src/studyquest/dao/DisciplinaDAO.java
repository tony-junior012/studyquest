package studyquest.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import studyquest.controller.repositorio.DisciplinaRepositorio;
import studyquest.model.Disciplina;
import studyquest.util.Conexao;

/**
 * Acesso à tabela {@code disciplina} via JDBC. A ligação com o usuário existe
 * apenas no banco (coluna usuario_id), sem novo atributo na classe Disciplina.
 */
public class DisciplinaDAO implements DisciplinaRepositorio {

    private static final String COLUNAS = "id, nome, professor, carga_horaria, periodo";

    private static final String SQL_INSERIR =
            "INSERT INTO disciplina (usuario_id, nome, professor, carga_horaria, periodo) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_ATUALIZAR =
            "UPDATE disciplina SET nome = ?, professor = ?, carga_horaria = ?, periodo = ? WHERE id = ?";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT " + COLUNAS + " FROM disciplina WHERE id = ?";
    private static final String SQL_LISTAR_POR_USUARIO =
            "SELECT " + COLUNAS + " FROM disciplina WHERE usuario_id = ? ORDER BY periodo, nome";
    private static final String SQL_EXCLUIR =
            "DELETE FROM disciplina WHERE id = ?";

    @Override
    public int inserir(int usuarioId, Disciplina disciplina) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, usuarioId);
            ps.setString(2, disciplina.getNome());
            ps.setString(3, disciplina.getProfessor());
            ps.setInt(4, disciplina.getCargaHoraria());
            ps.setInt(5, disciplina.getPeriodo());
            ps.executeUpdate();
            int id = ChavesGeradas.obter(ps);
            disciplina.setId(id);
            return id;
        } catch (SQLException e) {
            throw PersistenciaException.de("cadastrar a disciplina", null, e);
        }
    }

    @Override
    public void atualizar(int id, Disciplina disciplina) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_ATUALIZAR)) {
            ps.setString(1, disciplina.getNome());
            ps.setString(2, disciplina.getProfessor());
            ps.setInt(3, disciplina.getCargaHoraria());
            ps.setInt(4, disciplina.getPeriodo());
            ps.setInt(5, id);
            exigirLinhaAfetada(ps.executeUpdate(), id);
        } catch (SQLException e) {
            throw PersistenciaException.de("atualizar a disciplina", null, e);
        }
    }

    @Override
    public Disciplina buscarPorId(int id) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_BUSCAR_POR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs, "") : null;
            }
        } catch (SQLException e) {
            throw PersistenciaException.de("consultar a disciplina", null, e);
        }
    }

    @Override
    public List<Disciplina> listarPorUsuario(int usuarioId) {
        List<Disciplina> disciplinas = new ArrayList<>();
        try (PreparedStatement ps = conexao().prepareStatement(SQL_LISTAR_POR_USUARIO)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    disciplinas.add(mapear(rs, ""));
                }
            }
            return disciplinas;
        } catch (SQLException e) {
            throw PersistenciaException.de("listar as disciplinas", null, e);
        }
    }

    /**
     * Exclui a disciplina. Se houver tarefas vinculadas, o banco recusa
     * (ON DELETE RESTRICT) e o usuário recebe uma mensagem clara.
     */
    @Override
    public void excluir(int id) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_EXCLUIR)) {
            ps.setInt(1, id);
            exigirLinhaAfetada(ps.executeUpdate(), id);
        } catch (SQLException e) {
            throw PersistenciaException.de("excluir a disciplina",
                    "Não é possível excluir esta disciplina: existem tarefas vinculadas a ela.", e);
        }
    }

    /**
     * Converte a linha atual em Disciplina. O prefixo permite reutilizar o
     * mapeamento em consultas com JOIN (ex.: "d_" para colunas d_id, d_nome...).
     */
    static Disciplina mapear(ResultSet rs, String prefixo) throws SQLException {
        Disciplina disciplina = new Disciplina(
                rs.getString(prefixo + "nome"),
                rs.getString(prefixo + "professor"),
                rs.getInt(prefixo + "carga_horaria"),
                rs.getInt(prefixo + "periodo"));
        disciplina.setId(rs.getInt(prefixo + "id"));
        return disciplina;
    }

    private static void exigirLinhaAfetada(int linhas, int id) {
        if (linhas == 0) {
            throw new PersistenciaException("Disciplina não encontrada (ID: " + id + ").");
        }
    }

    private static Connection conexao() {
        return Conexao.getInstancia().getConexao();
    }
}
