package studyquest.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import studyquest.controller.repositorio.TarefaRepositorio;
import studyquest.model.Categoria;
import studyquest.model.Dificuldade;
import studyquest.model.Disciplina;
import studyquest.model.Status;
import studyquest.model.Tarefa;
import studyquest.util.Conexao;

/**
 * Acesso à tabela {@code tarefa} via JDBC.
 *
 * <p>No domínio a Tarefa guarda o objeto Disciplina; aqui ele é convertido na
 * chave estrangeira disciplina_id ao gravar e reconstruído (LEFT JOIN) ao ler.
 * Datas são gravadas como DATETIME a partir de LocalDateTime, sem texto.
 * O DAO não decide status nem recompensa: apenas grava o estado do objeto.</p>
 */
public class TarefaDAO implements TarefaRepositorio {

    /** Colunas da tarefa (prefixo t_) e da disciplina (prefixo d_), usadas também pelo SessaoFocoDAO. */
    static final String COLUNAS_TAREFA =
            "t.id AS t_id, t.titulo AS t_titulo, t.descricao AS t_descricao, t.data_limite AS t_data_limite, "
            + "t.data_conclusao AS t_data_conclusao, t.dificuldade AS t_dificuldade, t.categoria AS t_categoria, "
            + "t.status AS t_status, t.evidencia AS t_evidencia, t.recompensa_aplicada AS t_recompensa_aplicada, "
            + "d.id AS d_id, d.nome AS d_nome, d.professor AS d_professor, "
            + "d.carga_horaria AS d_carga_horaria, d.periodo AS d_periodo";

    /** Junção tarefa + disciplina opcional (tarefas de Lazer podem não ter disciplina). */
    static final String JUNCAO_DISCIPLINA = " LEFT JOIN disciplina d ON d.id = t.disciplina_id";

    private static final String SELECT_BASE =
            "SELECT " + COLUNAS_TAREFA + " FROM tarefa t" + JUNCAO_DISCIPLINA;

    private static final String SQL_INSERIR =
            "INSERT INTO tarefa (usuario_id, disciplina_id, titulo, descricao, data_limite, data_conclusao, "
            + "dificuldade, categoria, status, evidencia, recompensa_aplicada) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ATUALIZAR =
            "UPDATE tarefa SET disciplina_id = ?, titulo = ?, descricao = ?, data_limite = ?, data_conclusao = ?, "
            + "dificuldade = ?, categoria = ?, status = ?, evidencia = ?, recompensa_aplicada = ? WHERE id = ?";
    private static final String SQL_BUSCAR_POR_ID = SELECT_BASE + " WHERE t.id = ?";
    private static final String SQL_LISTAR_POR_DISCIPLINA =
            SELECT_BASE + " WHERE t.disciplina_id = ? ORDER BY t.data_limite";
    private static final String SQL_LISTAR_POR_STATUS =
            SELECT_BASE + " WHERE t.status = ? ORDER BY t.data_limite";
    private static final String SQL_LISTAR_POR_USUARIO =
            SELECT_BASE + " WHERE t.usuario_id = ? ORDER BY t.data_limite";
    private static final String SQL_LISTAR_TODAS = SELECT_BASE + " ORDER BY t.data_limite";
    private static final String SQL_EXCLUIR = "DELETE FROM tarefa WHERE id = ?";

    @Override
    public int inserir(int usuarioId, Tarefa tarefa) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, usuarioId);
            preencherCampos(ps, tarefa, 2);
            ps.executeUpdate();
            int id = ChavesGeradas.obter(ps);
            tarefa.setId(id);
            return id;
        } catch (SQLException e) {
            throw PersistenciaException.de("cadastrar a tarefa", null, e);
        }
    }

    @Override
    public void atualizar(int id, Tarefa tarefa) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_ATUALIZAR)) {
            int proximo = preencherCampos(ps, tarefa, 1);
            ps.setInt(proximo, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("Tarefa não encontrada (ID: " + id + ").");
            }
        } catch (SQLException e) {
            throw PersistenciaException.de("atualizar a tarefa", null, e);
        }
    }

    @Override
    public Tarefa buscarPorId(int id) {
        List<Tarefa> encontradas = consultar(SQL_BUSCAR_POR_ID, id, "consultar a tarefa");
        return encontradas.isEmpty() ? null : encontradas.get(0);
    }

    @Override
    public List<Tarefa> listarPorDisciplina(int disciplinaId) {
        return consultar(SQL_LISTAR_POR_DISCIPLINA, disciplinaId, "listar as tarefas da disciplina");
    }

    /**
     * @param status texto do status ("Pendente", "Atrasada", "Concluída" ou o nome do enum)
     */
    @Override
    public List<Tarefa> listarPorStatus(String status) {
        Status convertido = Status.deTexto(status);
        if (convertido == null) {
            throw new IllegalArgumentException("Status é obrigatório.");
        }
        return consultar(SQL_LISTAR_POR_STATUS, convertido.name(), "listar as tarefas por status");
    }

    @Override
    public List<Tarefa> listarPorUsuario(int usuarioId) {
        return consultar(SQL_LISTAR_POR_USUARIO, usuarioId, "listar as tarefas do usuário");
    }

    /**
     * Filtro da tela de missões. Só trechos fixos de SQL são acrescentados;
     * os valores vão sempre como parâmetros. Concluídas aparecem por último.
     */
    @Override
    public List<Tarefa> filtrar(int usuarioId, Integer disciplinaId, Status status) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE t.usuario_id = ?");
        List<Object> parametros = new ArrayList<>();
        parametros.add(usuarioId);
        if (disciplinaId != null) {
            sql.append(" AND t.disciplina_id = ?");
            parametros.add(disciplinaId);
        }
        if (status != null) {
            sql.append(" AND t.status = ?");
            parametros.add(status.name());
        }
        sql.append(" ORDER BY (t.status = 'CONCLUIDA'), t.data_limite");
        List<Tarefa> tarefas = new ArrayList<>();
        try (PreparedStatement ps = conexao().prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tarefas.add(mapear(rs));
                }
            }
            return tarefas;
        } catch (SQLException e) {
            throw PersistenciaException.de("filtrar as tarefas", null, e);
        }
    }

    @Override
    public List<Tarefa> listarTodas() {
        return consultar(SQL_LISTAR_TODAS, null, "listar as tarefas");
    }

    /**
     * Exclui a tarefa. Se houver sessões de foco registradas para ela, o banco
     * recusa (ON DELETE RESTRICT) para não apagar o histórico de estudo.
     */
    @Override
    public void excluir(int id) {
        try (PreparedStatement ps = conexao().prepareStatement(SQL_EXCLUIR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("Tarefa não encontrada (ID: " + id + ").");
            }
        } catch (SQLException e) {
            throw PersistenciaException.de("excluir a tarefa",
                    "Não é possível excluir esta tarefa: existem sessões de foco registradas para ela.", e);
        }
    }

    /**
     * Preenche, a partir da posição inicial, os campos comuns a INSERT e UPDATE.
     *
     * @return a próxima posição livre do comando
     */
    private static int preencherCampos(PreparedStatement ps, Tarefa tarefa, int inicio) throws SQLException {
        int i = inicio;
        Disciplina disciplina = tarefa.getDisciplina();
        if (disciplina == null) {
            ps.setNull(i++, Types.INTEGER);
        } else {
            if (disciplina.getId() == null) {
                throw new PersistenciaException("A disciplina da tarefa ainda não foi gravada.");
            }
            ps.setInt(i++, disciplina.getId());
        }
        ps.setString(i++, tarefa.getTitulo());
        ps.setString(i++, tarefa.getDescricao());
        ps.setObject(i++, tarefa.getDataLimite());
        ps.setObject(i++, tarefa.getDataConclusao());
        ps.setInt(i++, tarefa.getDificuldade().getValor());
        ps.setString(i++, tarefa.getCategoria().name());
        ps.setString(i++, tarefa.getStatus().name());
        ps.setString(i++, tarefa.getEvidenciaTexto());
        ps.setBoolean(i++, tarefa.recompensaFoiAplicada());
        return i;
    }

    /** Executa uma consulta com um parâmetro opcional e mapeia todas as linhas. */
    private static List<Tarefa> consultar(String sql, Object parametro, String acao) {
        List<Tarefa> tarefas = new ArrayList<>();
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            if (parametro != null) {
                ps.setObject(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tarefas.add(mapear(rs));
                }
            }
            return tarefas;
        } catch (SQLException e) {
            throw PersistenciaException.de(acao, null, e);
        }
    }

    /**
     * Reconstrói a Tarefa (e sua Disciplina, se houver) a partir das colunas
     * com prefixos t_ e d_. Usado também pelo SessaoFocoDAO.
     */
    static Tarefa mapear(ResultSet rs) throws SQLException {
        Disciplina disciplina = (rs.getObject("d_id") == null) ? null : DisciplinaDAO.mapear(rs, "d_");
        return Tarefa.restaurar(
                rs.getInt("t_id"),
                rs.getString("t_titulo"),
                rs.getString("t_descricao"),
                disciplina,
                rs.getObject("t_data_limite", LocalDateTime.class),
                rs.getObject("t_data_conclusao", LocalDateTime.class),
                Dificuldade.deValor(rs.getInt("t_dificuldade")),
                Categoria.valueOf(rs.getString("t_categoria")),
                Status.valueOf(rs.getString("t_status")),
                rs.getString("t_evidencia"),
                rs.getBoolean("t_recompensa_aplicada"));
    }

    private static Connection conexao() {
        return Conexao.getInstancia().getConexao();
    }
}
