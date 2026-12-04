package studyquest.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import studyquest.controller.repositorio.UsuarioRepositorio;
import studyquest.model.Usuario;
import studyquest.util.Conexao;

/**
 * Acesso à tabela {@code usuario} via JDBC. Grava apenas nome, XP total e
 * Energia; nível e limite de XP são recalculados pela classe Usuario ao carregar.
 */
public class UsuarioDAO implements UsuarioRepositorio {

    private static final String SQL_INSERIR =
            "INSERT INTO usuario (nome, xp_total, energia) VALUES (?, ?, ?)";
    private static final String SQL_ATUALIZAR =
            "UPDATE usuario SET nome = ?, xp_total = ?, energia = ? WHERE id = ?";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, nome, xp_total, energia FROM usuario WHERE id = ?";
    private static final String SQL_LISTAR =
            "SELECT id, nome, xp_total, energia FROM usuario ORDER BY nome";
    private static final String SQL_EXCLUIR =
            "DELETE FROM usuario WHERE id = ?";

    @Override
    public int inserir(Usuario usuario) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNome());
            ps.setInt(2, usuario.getXpTotal());
            ps.setInt(3, usuario.getEnergia());
            ps.executeUpdate();
            int id = ChavesGeradas.obter(ps);
            usuario.setId(id);
            return id;
        } catch (SQLException e) {
            throw PersistenciaException.de("cadastrar o usuário", null, e);
        }
    }

    @Override
    public void atualizar(int id, Usuario usuario) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_ATUALIZAR)) {
            ps.setString(1, usuario.getNome());
            ps.setInt(2, usuario.getXpTotal());
            ps.setInt(3, usuario.getEnergia());
            ps.setInt(4, id);
            exigirLinhaAfetada(ps.executeUpdate(), id);
        } catch (SQLException e) {
            throw PersistenciaException.de("atualizar o usuário", null, e);
        }
    }

    @Override
    public Usuario buscarPorId(int id) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_BUSCAR_POR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw PersistenciaException.de("consultar o usuário", null, e);
        }
    }

    @Override
    public List<Usuario> listar() {
        List<Usuario> usuarios = new ArrayList<>();
        try (PreparedStatement ps = conexao().prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
            return usuarios;
        } catch (SQLException e) {
            throw PersistenciaException.de("listar os usuários", null, e);
        }
    }

    /**
     * Exclui o usuário. O banco impede a exclusão (ON DELETE RESTRICT) se ele
     * ainda tiver disciplinas ou tarefas, preservando o histórico do estudante.
     */
    @Override
    public void excluir(int id) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_EXCLUIR)) {
            ps.setInt(1, id);
            exigirLinhaAfetada(ps.executeUpdate(), id);
        } catch (SQLException e) {
            throw PersistenciaException.de("excluir o usuário",
                    "Não é possível excluir este usuário: ele ainda possui disciplinas ou tarefas cadastradas.", e);
        }
    }

    /** Converte a linha atual do ResultSet em Usuario (nível derivado do XP). */
    private static Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario(rs.getString("nome"), rs.getInt("xp_total"), rs.getInt("energia"));
        usuario.setId(rs.getInt("id"));
        return usuario;
    }

    private static void exigirLinhaAfetada(int linhas, int id) {
        if (linhas == 0) {
            throw new PersistenciaException("Usuário não encontrado (ID: " + id + ").");
        }
    }

    private static Connection conexao() {
        return Conexao.getInstancia().getConexao();
    }
}
