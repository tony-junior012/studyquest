package studyquest.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assume;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import studyquest.controller.GamificacaoController;
import studyquest.controller.RegraNegocioException;
import studyquest.controller.ResultadoRecompensa;
import studyquest.controller.SessaoFocoController;
import studyquest.controller.TarefaController;
import studyquest.model.Categoria;
import studyquest.model.Disciplina;
import studyquest.model.SessaoFoco;
import studyquest.model.Status;
import studyquest.model.Tarefa;
import studyquest.model.Usuario;
import studyquest.util.Conexao;
import static org.junit.Assert.*;

/**
 * Teste de integração com um MySQL REAL (DAOs + controllers + transações).
 *
 * <p>Só executa se a variável de ambiente STUDYQUEST_TEST_DB_URL apontar para
 * um banco de TESTE já criado com sql/01_create_tables.sql (usuário e senha em
 * STUDYQUEST_TEST_DB_USER / STUDYQUEST_TEST_DB_PASSWORD). Sem ela, o teste é
 * ignorado, para nunca gravar no banco do dia a dia por acidente. Cada teste
 * cria um usuário próprio e apaga apenas os registros que criou.</p>
 */
public class PersistenciaIntegracaoTest {

    private static final LocalDateTime PRAZO = LocalDateTime.of(2026, 12, 20, 23, 59);

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final TarefaDAO tarefaDAO = new TarefaDAO();
    private final SessaoFocoDAO sessaoDAO = new SessaoFocoDAO();
    private final TransacaoJDBC transacao = new TransacaoJDBC();

    private final List<Integer> usuariosCriados = new ArrayList<>();
    private int usuarioId;

    @BeforeClass
    public static void configurarBancoDeTeste() {
        String url = System.getenv("STUDYQUEST_TEST_DB_URL");
        Assume.assumeTrue("STUDYQUEST_TEST_DB_URL não definida: teste de integração ignorado.", url != null);
        System.setProperty("studyquest.db.url", url);
        System.setProperty("studyquest.db.user", valorOuPadrao("STUDYQUEST_TEST_DB_USER", "root"));
        System.setProperty("studyquest.db.password", valorOuPadrao("STUDYQUEST_TEST_DB_PASSWORD", ""));
        assertTrue("Banco de teste inacessível.", Conexao.getInstancia().testarConexao());
    }

    @AfterClass
    public static void fecharConexao() {
        Conexao.getInstancia().fecharConexao();
    }

    @Before
    public void criarUsuario() {
        usuarioId = criarUsuario("Estudante Teste");
    }

    @After
    public void limparRegistrosCriados() throws SQLException {
        Connection c = Conexao.getInstancia().getConexao();
        for (int id : usuariosCriados) {
            executar(c, "DELETE s FROM sessao_foco s JOIN tarefa t ON t.id = s.tarefa_id WHERE t.usuario_id = ?", id);
            executar(c, "DELETE FROM tarefa WHERE usuario_id = ?", id);
            executar(c, "DELETE FROM disciplina WHERE usuario_id = ?", id);
            executar(c, "DELETE FROM usuario WHERE id = ?", id);
        }
    }

    @Test
    public void singletonDevolveSempreAMesmaInstancia() {
        assertSame(Conexao.getInstancia(), Conexao.getInstancia());
        assertSame(Conexao.getInstancia().getConexao(), Conexao.getInstancia().getConexao());
    }

    @Test
    public void crudDeUsuarioReconstroiNivelPeloXp() {
        Usuario usuario = usuarioDAO.buscarPorId(usuarioId);
        assertEquals("Estudante Teste", usuario.getNome());
        assertEquals(1, usuario.getNivel());

        usuario.setNome("Estudante Editado");
        usuario.ganharXp(150);
        usuario.reduzirEnergia(30);
        usuarioDAO.atualizar(usuarioId, usuario);

        Usuario relido = usuarioDAO.buscarPorId(usuarioId);
        assertEquals("Estudante Editado", relido.getNome());
        assertEquals(150, relido.getXpTotal());
        assertEquals(2, relido.getNivel());              // derivado, não gravado
        assertEquals(300, relido.getLimiteXpProximoNivel());
        assertEquals(70, relido.getEnergia());
        assertTrue(usuarioDAO.listar().stream().anyMatch(u -> u.getId() == usuarioId));
        assertNull(usuarioDAO.buscarPorId(Integer.MAX_VALUE));
    }

    @Test
    public void crudDeDisciplinaPorUsuario() {
        Disciplina poo = novaDisciplina("POO");
        disciplinaDAO.inserir(usuarioId, poo);
        assertNotNull(poo.getId());

        poo.setProfessor("Giuvane Conti");
        disciplinaDAO.atualizar(poo.getId(), poo);

        Disciplina relida = disciplinaDAO.buscarPorId(poo.getId());
        assertEquals("Giuvane Conti", relida.getProfessor());
        assertEquals(poo, relida); // mesma linha => iguais pelo id
        assertEquals(1, disciplinaDAO.listarPorUsuario(usuarioId).size());

        disciplinaDAO.excluir(poo.getId());
        assertNull(disciplinaDAO.buscarPorId(poo.getId()));
    }

    @Test
    public void tarefaGravaChaveEstrangeiraEDatasTipadas() {
        Disciplina poo = novaDisciplina("POO");
        disciplinaDAO.inserir(usuarioId, poo);
        Tarefa estudo = new Tarefa("Entrega", "Implementar DAOs", poo, PRAZO, 3, Categoria.ESTUDO);
        Tarefa lazer = new Tarefa("Caminhada", null, null, PRAZO.minusDays(2), 1, Categoria.LAZER);
        tarefaDAO.inserir(usuarioId, estudo);
        tarefaDAO.inserir(usuarioId, lazer);

        Tarefa relida = tarefaDAO.buscarPorId(estudo.getId());
        assertEquals(PRAZO, relida.getDataLimite());     // LocalDateTime <-> DATETIME, sem String
        assertEquals(poo, relida.getDisciplina());       // FK reconstruída como objeto
        assertEquals("POO", relida.getDisciplina().getNome());
        assertNull(tarefaDAO.buscarPorId(lazer.getId()).getDisciplina());

        assertEquals(1, tarefaDAO.listarPorDisciplina(poo.getId()).size());
        assertEquals(2, tarefaDAO.listarPorUsuario(usuarioId).size());
        assertEquals("Caminhada", tarefaDAO.listarPorUsuario(usuarioId).get(0).getTitulo()); // ordem por prazo
        assertTrue(tarefaDAO.listarPorStatus("Pendente").stream().anyMatch(t -> t.getId().equals(estudo.getId())));

        relida.setEvidencia("C:/entregas/dao.zip");
        tarefaDAO.atualizar(relida.getId(), relida);
        assertEquals("C:/entregas/dao.zip", tarefaDAO.buscarPorId(relida.getId()).getEvidenciaTexto());
        relida.setEvidencia(null);
        tarefaDAO.atualizar(relida.getId(), relida);
        assertNull(tarefaDAO.buscarPorId(relida.getId()).getEvidencia());
    }

    @Test
    public void naoExcluiDisciplinaComTarefas() {
        Disciplina poo = novaDisciplina("POO");
        disciplinaDAO.inserir(usuarioId, poo);
        tarefaDAO.inserir(usuarioId, new Tarefa("Lista", "", poo, PRAZO, 2, Categoria.ESTUDO));
        try {
            disciplinaDAO.excluir(poo.getId());
            fail("Exclusão deveria ser bloqueada pela chave estrangeira.");
        } catch (PersistenciaException e) {
            assertTrue(e.getMessage().contains("existem tarefas vinculadas"));
            assertTrue(e.getCause() instanceof SQLException); // detalhe técnico preservado
        }
        assertNotNull(disciplinaDAO.buscarPorId(poo.getId()));
    }

    @Test
    public void concluirERecompensarPersisteSemDuplicar() {
        Disciplina poo = novaDisciplina("POO");
        disciplinaDAO.inserir(usuarioId, poo);
        TarefaController tarefas = new TarefaController(tarefaDAO, disciplinaDAO);
        GamificacaoController gamificacao = new GamificacaoController(usuarioDAO, tarefaDAO, transacao);

        int tarefaId = tarefas.criarTarefa(usuarioId, "Entrega", "", poo.getId(), PRAZO, 3, "Estudo");
        tarefas.concluirTarefa(tarefaId, PRAZO.minusHours(1));
        ResultadoRecompensa r = gamificacao.aplicarRecompensaTarefa(usuarioId, tarefaId);
        assertEquals(60, r.getXpGanho());

        Tarefa relida = tarefaDAO.buscarPorId(tarefaId);
        assertEquals(Status.CONCLUIDA, relida.getStatus());
        assertEquals(PRAZO.minusHours(1), relida.getDataConclusao());
        assertTrue(relida.recompensaFoiAplicada());
        assertEquals(60, usuarioDAO.buscarPorId(usuarioId).getXpTotal());
        assertEquals(100, usuarioDAO.buscarPorId(usuarioId).getEnergia());

        try {
            gamificacao.aplicarRecompensaTarefa(usuarioId, tarefaId); // após reler do banco
            fail("Recompensa repetida deveria ser recusada.");
        } catch (RegraNegocioException esperado) {
            // ok
        }
        assertEquals(60, usuarioDAO.buscarPorId(usuarioId).getXpTotal());
    }

    @Test
    public void sessaoDeFocoGravaXpEHistorico() {
        Disciplina poo = novaDisciplina("POO");
        disciplinaDAO.inserir(usuarioId, poo);
        Tarefa tarefa = new Tarefa("Estudar JDBC", "", poo, PRAZO, 2, Categoria.ESTUDO);
        tarefaDAO.inserir(usuarioId, tarefa);
        GamificacaoController gamificacao = new GamificacaoController(usuarioDAO, tarefaDAO, transacao);
        SessaoFocoController foco = new SessaoFocoController(sessaoDAO, tarefaDAO, gamificacao, transacao);

        LocalDateTime inicio = LocalDateTime.of(2026, 12, 4, 14, 0);
        foco.registrarSessaoEConverterXp(usuarioId, tarefa.getId(), inicio, 25);

        List<SessaoFoco> sessoes = sessaoDAO.listarPorTarefa(tarefa.getId());
        assertEquals(1, sessoes.size());
        assertEquals(inicio, sessoes.get(0).getDataHoraInicio());
        assertTrue(sessoes.get(0).recompensaFoiAplicada());
        assertEquals("Estudar JDBC", sessoes.get(0).getTarefa().getTitulo());
        assertEquals(25, usuarioDAO.buscarPorId(usuarioId).getXpTotal());

        assertEquals(1, sessaoDAO.listarPorPeriodo(inicio, inicio.plusMinutes(1)).stream()
                .filter(s -> s.getTarefa().getId().equals(tarefa.getId())).count());
        assertEquals(0, sessaoDAO.listarPorPeriodo(inicio.plusMinutes(1), inicio.plusDays(1)).stream()
                .filter(s -> s.getTarefa().getId().equals(tarefa.getId())).count());

        try {
            tarefaDAO.excluir(tarefa.getId());
            fail("Tarefa com sessões não deve ser excluída.");
        } catch (PersistenciaException e) {
            assertTrue(e.getMessage().contains("sessões de foco"));
        }
    }

    @Test
    public void falhaDentroDaTransacaoDesfazTudo() {
        try {
            transacao.executar(() -> {
                Usuario usuario = usuarioDAO.buscarPorId(usuarioId);
                usuario.ganharXp(500);
                usuarioDAO.atualizar(usuarioId, usuario);
                // Sessão de tarefa inexistente: o banco recusa pela chave estrangeira.
                Tarefa fantasma = Tarefa.restaurar(Integer.MAX_VALUE, "X", "", null, PRAZO, null,
                        studyquest.model.Dificuldade.UM, Categoria.LAZER, Status.PENDENTE, null, false);
                return sessaoDAO.inserir(new SessaoFoco(PRAZO, 25, fantasma));
            });
            fail("A inserção deveria falhar.");
        } catch (PersistenciaException e) {
            assertTrue(e.getMessage().contains("registro relacionado não existe"));
        }
        assertEquals("XP não pode ficar gravado após rollback.", 0, usuarioDAO.buscarPorId(usuarioId).getXpTotal());
    }

    @Test
    public void alterarTarefaDeEstudoParaLazerSemDisciplina() {
        Disciplina poo = novaDisciplina("POO");
        disciplinaDAO.inserir(usuarioId, poo);
        TarefaController tarefas = new TarefaController(tarefaDAO, disciplinaDAO);
        int id = tarefas.criarTarefa(usuarioId, "Leitura", "", poo.getId(), PRAZO, 1, "Estudo");

        tarefas.alterarTarefa(id, "Leitura livre", "", null, PRAZO, 1, "Lazer");

        Tarefa relida = tarefaDAO.buscarPorId(id);
        assertEquals(Categoria.LAZER, relida.getCategoria());
        assertNull(relida.getDisciplina());
    }

    @Test
    public void usuarioComDisciplinasNaoPodeSerExcluido() {
        disciplinaDAO.inserir(usuarioId, novaDisciplina("POO"));
        try {
            usuarioDAO.excluir(usuarioId);
            fail("Exclusão deveria ser bloqueada.");
        } catch (PersistenciaException e) {
            assertTrue(e.getMessage().contains("possui disciplinas ou tarefas"));
        }
        int vazio = criarUsuario("Sem vínculos");
        usuarioDAO.excluir(vazio);
        assertNull(usuarioDAO.buscarPorId(vazio));
    }

    private int criarUsuario(String nome) {
        int id = usuarioDAO.inserir(new Usuario(nome));
        usuariosCriados.add(id);
        return id;
    }

    private static Disciplina novaDisciplina(String nome) {
        return new Disciplina(nome, "Professor Teste", 60, 2);
    }

    private static void executar(Connection c, String sql, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static String valorOuPadrao(String variavel, String padrao) {
        String valor = System.getenv(variavel);
        return (valor == null) ? padrao : valor;
    }
}
