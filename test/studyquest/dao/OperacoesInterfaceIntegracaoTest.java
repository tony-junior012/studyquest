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
import studyquest.controller.DisciplinaController;
import studyquest.controller.GamificacaoController;
import studyquest.controller.ProgressoUsuario;
import studyquest.controller.RegraNegocioException;
import studyquest.controller.ResultadoRecompensa;
import studyquest.controller.SessaoFocoController;
import studyquest.controller.TarefaController;
import studyquest.controller.UsuarioController;
import studyquest.model.SessaoFoco;
import studyquest.model.Status;
import studyquest.model.Tarefa;
import studyquest.util.Conexao;
import static org.junit.Assert.*;

/**
 * Integração das operações usadas pela interface gráfica (filtros, conclusão
 * com recompensa, atualização de atrasos, histórico por período, exclusões).
 * Mesmas condições do PersistenciaIntegracaoTest: só roda com
 * STUDYQUEST_TEST_DB_URL apontando para um banco de TESTE.
 */
public class OperacoesInterfaceIntegracaoTest {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final TarefaDAO tarefaDAO = new TarefaDAO();
    private final TransacaoJDBC transacao = new TransacaoJDBC();
    private final UsuarioController usuarios = new UsuarioController(usuarioDAO);
    private final DisciplinaController disciplinas = new DisciplinaController(disciplinaDAO, usuarioDAO);
    private final TarefaController tarefas = new TarefaController(tarefaDAO, disciplinaDAO);
    private final GamificacaoController gamificacao = new GamificacaoController(usuarioDAO, tarefaDAO, transacao);
    private final SessaoFocoController sessoes =
            new SessaoFocoController(new SessaoFocoDAO(), tarefaDAO, gamificacao, transacao);

    private final List<Integer> usuariosCriados = new ArrayList<>();
    private int usuarioId;
    private int poo;
    private int calculo;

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
    public void preparar() {
        usuarioId = usuarios.cadastrarUsuario("Estudante Interface");
        usuariosCriados.add(usuarioId);
        poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Professor Teste", 60, 2);
        calculo = disciplinas.cadastrarDisciplina(usuarioId, "Cálculo", "Professor Teste", 90, 2);
    }

    @After
    public void limpar() throws SQLException {
        Connection c = Conexao.getInstancia().getConexao();
        for (int id : usuariosCriados) {
            executar(c, "DELETE s FROM sessao_foco s JOIN tarefa t ON t.id = s.tarefa_id WHERE t.usuario_id = ?", id);
            executar(c, "DELETE FROM tarefa WHERE usuario_id = ?", id);
            executar(c, "DELETE FROM disciplina WHERE usuario_id = ?", id);
            executar(c, "DELETE FROM usuario WHERE id = ?", id);
        }
    }

    @Test
    public void filtrosAlteramAConsultaNoBanco() {
        LocalDateTime agora = LocalDateTime.now();
        int a = tarefas.criarTarefa(usuarioId, "Lista POO", "", poo, agora.plusDays(2), 2, "Estudo");
        int b = tarefas.criarTarefa(usuarioId, "Lista Cálculo", "", calculo, agora.plusDays(1), 3, "Estudo");
        tarefas.criarTarefa(usuarioId, "Cinema", "", null, agora.plusDays(3), 1, "Lazer");
        gamificacao.concluirTarefaComRecompensa(usuarioId, a, agora);

        assertEquals(3, tarefas.filtrar(usuarioId, null, null).size());
        assertEquals(1, tarefas.filtrar(usuarioId, poo, null).size());
        assertEquals(1, tarefas.filtrar(usuarioId, null, Status.CONCLUIDA).size());
        assertEquals(2, tarefas.filtrar(usuarioId, null, Status.PENDENTE).size());
        assertEquals(0, tarefas.filtrar(usuarioId, poo, Status.PENDENTE).size());
        List<Tarefa> calc = tarefas.filtrar(usuarioId, calculo, Status.PENDENTE);
        assertEquals(1, calc.size());
        assertEquals(Integer.valueOf(b), calc.get(0).getId());
        // Concluídas aparecem por último.
        List<Tarefa> todas = tarefas.filtrar(usuarioId, null, null);
        assertEquals(Status.CONCLUIDA, todas.get(todas.size() - 1).getStatus());
        // Outro usuário não enxerga essas tarefas.
        int outro = usuarios.cadastrarUsuario("Outro estudante");
        usuariosCriados.add(outro);
        assertTrue(tarefas.filtrar(outro, null, null).isEmpty());
    }

    @Test
    public void concluirComRecompensaGravaTudoJunto() {
        LocalDateTime agora = LocalDateTime.now();
        int id = tarefas.criarTarefa(usuarioId, "Trabalho", "", poo, agora.plusDays(1), 4, "Estudo");
        ResultadoRecompensa r = gamificacao.concluirTarefaComRecompensa(usuarioId, id, agora);
        assertEquals(80, r.getXpGanho());

        Tarefa relida = tarefas.buscarPorId(id);
        assertTrue(relida.estaConcluida());
        assertTrue(relida.recompensaFoiAplicada());
        ProgressoUsuario p = usuarios.consultarProgresso(usuarioId);
        assertEquals(80, p.getXpTotal());
        assertEquals(0, p.getXpInicioNivel());
        assertEquals(20, p.getXpFaltante());

        try {
            gamificacao.concluirTarefaComRecompensa(usuarioId, id, agora);
            fail("Não deveria concluir duas vezes.");
        } catch (RegraNegocioException esperado) {
            // ok
        }
        assertEquals(80, usuarios.consultarProgresso(usuarioId).getXpTotal());
    }

    @Test
    public void atualizarStatusMarcaAtrasadasEGravaSoAsAlteradas() {
        LocalDateTime agora = LocalDateTime.now();
        int vencida = tarefas.criarTarefa(usuarioId, "Vencida", "", poo, agora.minusDays(1), 2, "Estudo");
        int futura = tarefas.criarTarefa(usuarioId, "Futura", "", poo, agora.plusDays(1), 2, "Estudo");
        assertEquals(1, tarefas.atualizarStatusDasTarefas(usuarioId, agora));
        assertEquals(Status.ATRASADA, tarefas.buscarPorId(vencida).getStatus());
        assertEquals(Status.PENDENTE, tarefas.buscarPorId(futura).getStatus());
        assertEquals(0, tarefas.atualizarStatusDasTarefas(usuarioId, agora));
        // Novo prazo no futuro volta para Pendente.
        tarefas.alterarTarefa(vencida, "Vencida", "", poo, agora.plusDays(2), 2, "Estudo");
        assertEquals(1, tarefas.atualizarStatusDasTarefas(usuarioId, agora));
        assertEquals(Status.PENDENTE, tarefas.buscarPorId(vencida).getStatus());
    }

    @Test
    public void historicoDeFocoPorUsuarioEPeriodo() {
        LocalDateTime agora = LocalDateTime.now().withNano(0);
        int id = tarefas.criarTarefa(usuarioId, "Estudar", "", poo, agora.plusDays(1), 2, "Estudo");
        sessoes.registrarSessaoEConverterXp(usuarioId, id, agora.minusDays(10), 30);
        sessoes.registrarSessaoEConverterXp(usuarioId, id, agora.minusHours(1), 25);

        List<SessaoFoco> semana = sessoes.listarPorUsuarioEPeriodo(usuarioId, agora.minusDays(6), agora.plusMinutes(1));
        assertEquals(1, semana.size());
        assertEquals(25, semana.get(0).getDuracaoMinutos());
        List<SessaoFoco> mes = sessoes.listarPorUsuarioEPeriodo(usuarioId, agora.minusDays(29), agora.plusMinutes(1));
        assertEquals(2, mes.size());
        assertTrue("Mais recentes primeiro", mes.get(0).getDataHoraInicio().isAfter(mes.get(1).getDataHoraInicio()));
        assertEquals(55, usuarios.consultarProgresso(usuarioId).getXpTotal());

        // Tarefa com sessões não pode ser excluída (ON DELETE RESTRICT).
        try {
            tarefas.excluirTarefa(id);
            fail("Exclusão deveria ser recusada.");
        } catch (RuntimeException esperado) {
            assertNotNull(tarefas.buscarPorId(id));
        }
    }

    @Test
    public void exclusoesRespeitamVinculos() {
        int id = tarefas.criarTarefa(usuarioId, "Avulsa", "", poo, LocalDateTime.now().plusDays(1), 1, "Estudo");
        try {
            disciplinas.excluirDisciplina(poo);
            fail("Disciplina com tarefa não deveria ser excluída.");
        } catch (RuntimeException esperado) {
            // ok
        }
        try {
            usuarios.excluirUsuario(usuarioId);
            fail("Usuário com vínculos não deveria ser excluído.");
        } catch (RuntimeException esperado) {
            // ok
        }
        tarefas.excluirTarefa(id);
        disciplinas.excluirDisciplina(poo);
        disciplinas.excluirDisciplina(calculo);
        usuarios.excluirUsuario(usuarioId);
        assertTrue(usuarios.listarUsuarios().stream().noneMatch(u -> u.getId() == usuarioId));
    }

    @Test
    public void evidenciaPodeSerAnexadaERemovida() {
        int id = tarefas.criarTarefa(usuarioId, "Com evidência", "", poo, LocalDateTime.now().plusDays(1), 1, "Estudo");
        tarefas.anexarEvidencia(id, "https://exemplo.org/entrega");
        assertEquals("https://exemplo.org/entrega", tarefas.buscarPorId(id).getEvidenciaString());
        tarefas.anexarEvidencia(id, null);
        assertFalse(tarefas.buscarPorId(id).temEvidencia());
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
