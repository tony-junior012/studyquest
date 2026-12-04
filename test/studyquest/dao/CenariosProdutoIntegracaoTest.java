package studyquest.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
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
import studyquest.controller.RecursoNaoEncontradoException;
import studyquest.controller.RegraNegocioException;
import studyquest.controller.ResultadoRecompensa;
import studyquest.controller.SessaoFocoController;
import studyquest.controller.TarefaController;
import studyquest.controller.UsuarioController;
import studyquest.model.Disciplina;
import studyquest.model.SessaoFoco;
import studyquest.model.Status;
import studyquest.model.Tarefa;
import studyquest.util.Conexao;
import studyquest.util.StudyQuestException;
import static org.junit.Assert.*;

/**
 * Cenários de uso do produto integrado: controllers + regras do domínio +
 * DAOs + JDBC + MySQL, na mesma composição usada pela interface gráfica
 * (studyquest.view.ContextoApp). Os valores esperados de XP, nível e Energia
 * vêm da tabela de gamificação do grupo (DOCUMENTACAO.md): Estudo no prazo
 * = dificuldade x 20 e Energia +5; com atraso = 50% e Energia -15; Lazer =
 * 0 XP e Energia +10; foco = 1 XP/min; níveis em 100, 300, 600...
 *
 * <p>Só roda com STUDYQUEST_TEST_DB_URL apontando para um banco de TESTE.
 * Cada teste cria um usuário próprio e apaga somente o que criou.</p>
 */
public class CenariosProdutoIntegracaoTest {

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

    private static String urlTeste;
    private final List<Integer> usuariosCriados = new ArrayList<>();
    private int usuarioId;
    private LocalDateTime agora;

    @BeforeClass
    public static void configurarBancoDeTeste() {
        urlTeste = System.getenv("STUDYQUEST_TEST_DB_URL");
        Assume.assumeTrue("STUDYQUEST_TEST_DB_URL não definida: teste de integração ignorado.", urlTeste != null);
        configurarUrl(urlTeste);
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
        configurarUrl(urlTeste);
        agora = LocalDateTime.now().withSecond(0).withNano(0);
        usuarioId = novoUsuario("Estudante Cenário");
    }

    @After
    public void limpar() throws SQLException {
        configurarUrl(urlTeste);
        Conexao.getInstancia().fecharConexao(); // garante conexão saudável para a limpeza
        Connection c = Conexao.getInstancia().getConexao();
        for (int id : usuariosCriados) {
            executar(c, "DELETE s FROM sessao_foco s JOIN tarefa t ON t.id = s.tarefa_id WHERE t.usuario_id = ?", id);
            executar(c, "DELETE FROM tarefa WHERE usuario_id = ?", id);
            executar(c, "DELETE FROM disciplina WHERE usuario_id = ?", id);
            executar(c, "DELETE FROM usuario WHERE id = ?", id);
        }
    }

    // ------------------------------------------------------------ Disciplinas

    @Test
    public void c01_crudDeDisciplinaRespeitaDependencias() {
        int id = disciplinas.cadastrarDisciplina(usuarioId, "Estruturas de Dados", "Prof. Teste", "60", "2");
        Disciplina lida = disciplinas.buscarPorId(id);
        assertEquals("Estruturas de Dados", lida.getNome());
        assertEquals(60, lida.getCargaHoraria());

        disciplinas.editarDisciplina(id, "Estruturas de Dados II", "Prof. Teste", "75", "3");
        lida = disciplinas.buscarPorId(id);
        assertEquals("Estruturas de Dados II", lida.getNome());
        assertEquals(75, lida.getCargaHoraria());
        assertEquals(3, lida.getPeriodo());
        assertEquals(1, disciplinas.listarPorUsuario(usuarioId).size());

        int tarefa = tarefas.criarTarefa(usuarioId, "Lista 1", "", id, agora.plusDays(1), 2, "Estudo");
        RuntimeException erro = falha(() -> disciplinas.excluirDisciplina(id));
        assertTrue(erro.getMessage(), erro.getMessage().toLowerCase().contains("tarefa"));
        assertNotNull("Disciplina deve continuar no banco", disciplinas.buscarPorId(id));

        tarefas.excluirTarefa(tarefa);
        disciplinas.excluirDisciplina(id);
        assertTrue(disciplinas.listarPorUsuario(usuarioId).isEmpty());
    }

    @Test
    public void c02_disciplinaRejeitaEntradasInvalidasSemGravar() {
        assertMensagem(() -> disciplinas.cadastrarDisciplina(usuarioId, "", "Prof", "60", "1"), "Nome");
        assertMensagem(() -> disciplinas.cadastrarDisciplina(usuarioId, "POO", "   ", "60", "1"), "Professor");
        assertMensagem(() -> disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", "abc", "1"), "Carga");
        assertMensagem(() -> disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", "", "1"), "Carga");
        assertMensagem(() -> disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", "0", "1"), "Carga");
        assertMensagem(() -> disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", "60", "13"), "Período");
        assertMensagem(() -> disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", "60", "0"), "Período");
        // Texto maior que a coluna VARCHAR(100): o banco recusa e a mensagem é amigável.
        assertMensagem(() -> disciplinas.cadastrarDisciplina(usuarioId, repetir('x', 101), "Prof", 60, 1),
                "maior que o permitido");
        // Referências inexistentes.
        assertTrue(falha(() -> disciplinas.cadastrarDisciplina(Integer.MAX_VALUE, "POO", "Prof", 60, 1))
                instanceof RecursoNaoEncontradoException);
        assertTrue(falha(() -> disciplinas.editarDisciplina(Integer.MAX_VALUE, "POO", "Prof", 60, 1))
                instanceof RecursoNaoEncontradoException);
        assertTrue(falha(() -> disciplinas.excluirDisciplina(Integer.MAX_VALUE))
                instanceof RecursoNaoEncontradoException);

        assertTrue("Nenhuma disciplina inválida pode ter sido gravada", disciplinas.listarPorUsuario(usuarioId).isEmpty());

        // Edição inválida mantém os dados anteriores no banco.
        int id = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        falha(() -> disciplinas.editarDisciplina(id, "POO", "Prof", "60", "99"));
        assertEquals(2, disciplinas.buscarPorId(id).getPeriodo());
    }

    // ---------------------------------------------------------------- Tarefas

    @Test
    public void c03_crudDeTarefaComCategoriasDificuldadePrazoEEvidencia() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        int id = tarefas.criarTarefa(usuarioId, "Trabalho final", "Entrega do projeto", poo,
                "20/12/2099 23:59", "4", "Estudo");
        Tarefa t = tarefas.buscarPorId(id);
        assertEquals("Trabalho final", t.getTitulo());
        assertEquals(LocalDateTime.of(2099, 12, 20, 23, 59), t.getDataLimite());
        assertEquals(4, t.getDificuldadeValor());
        assertEquals(Status.PENDENTE, t.getStatus());
        assertEquals("POO", t.getDisciplina().getNome());

        // Estudo -> Lazer sem disciplina; prazo e dificuldade alterados.
        tarefas.alterarTarefa(id, "Descanso", "", null, agora.plusDays(3), 1, "Lazer");
        t = tarefas.buscarPorId(id);
        assertEquals("Lazer", t.getCategoriaTexto());
        assertNull(t.getDisciplina());
        assertEquals(1, t.getDificuldadeValor());

        // Lazer -> Estudo exige disciplina.
        assertMensagem(() -> tarefas.alterarTarefa(id, "Descanso", "", null, agora.plusDays(3), 1, "Estudo"),
                "disciplina");
        tarefas.alterarTarefa(id, "Revisão", "", poo, agora.plusDays(3), 3, "Estudo");
        assertEquals("Estudo", tarefas.buscarPorId(id).getCategoriaTexto());

        // Evidência: anexar arquivo, trocar por link, remover.
        tarefas.anexarEvidencia(id, "C:\\Estudos\\resumo.pdf");
        assertEquals("C:\\Estudos\\resumo.pdf", tarefas.buscarPorId(id).getEvidenciaString());
        tarefas.anexarEvidencia(id, "https://exemplo.org/entrega");
        assertEquals("https://exemplo.org/entrega", tarefas.buscarPorId(id).getEvidenciaString());
        assertMensagem(() -> tarefas.anexarEvidencia(id, "   "), "Evidência");
        assertEquals("Evidência em branco não substitui a anterior",
                "https://exemplo.org/entrega", tarefas.buscarPorId(id).getEvidenciaString());
        tarefas.anexarEvidencia(id, null);
        assertFalse(tarefas.buscarPorId(id).temEvidencia());

        tarefas.excluirTarefa(id);
        assertTrue(falha(() -> tarefas.buscarPorId(id)) instanceof RecursoNaoEncontradoException);
    }

    @Test
    public void c04_tarefaRejeitaEntradasInvalidasSemGravar() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "", "", poo, agora.plusDays(1), 2, "Estudo"), "Título");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", poo, agora.plusDays(1), 6, "Estudo"), "Dificuldade");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", poo, agora.plusDays(1), 0, "Estudo"), "Dificuldade");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", poo, agora.plusDays(1), 2, "Trabalho"), "Categoria");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", null, agora.plusDays(1), 2, "Estudo"), "disciplina");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", poo, (LocalDateTime) null, 2, "Estudo"), "Data");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", poo, "abc", "2", "Estudo"), "Data limite");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", poo, "", "2", "Estudo"), "Data limite");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", poo, "20/12/2099 23:59", "x", "Estudo"), "Dificuldade");
        // Data de calendário inexistente não pode ser "corrigida" silenciosamente.
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", poo, "31/02/2099 10:00", "2", "Estudo"), "Data limite");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, "T", "", poo, "10/13/2099 10:00", "2", "Estudo"), "Data limite");
        assertMensagem(() -> tarefas.criarTarefa(usuarioId, repetir('t', 151), "", poo, agora.plusDays(1), 2, "Estudo"),
                "maior que o permitido");
        assertTrue(falha(() -> tarefas.criarTarefa(usuarioId, "T", "", Integer.MAX_VALUE, agora.plusDays(1), 2, "Estudo"))
                instanceof RecursoNaoEncontradoException);
        assertMensagem(() -> tarefas.criarTarefa(Integer.MAX_VALUE, "T", "", null, agora.plusDays(1), 2, "Lazer"),
                "não existe");
        assertTrue(falha(() -> tarefas.alterarTarefa(Integer.MAX_VALUE, "T", "", poo, agora, 2, "Estudo"))
                instanceof RecursoNaoEncontradoException);
        assertTrue(falha(() -> tarefas.excluirTarefa(Integer.MAX_VALUE)) instanceof RecursoNaoEncontradoException);
        assertTrue(falha(() -> tarefas.anexarEvidencia(Integer.MAX_VALUE, "x")) instanceof RecursoNaoEncontradoException);

        assertTrue("Nenhuma tarefa inválida pode ter sido gravada", tarefas.listarPorUsuario(usuarioId).isEmpty());
    }

    // --------------------------------------------------- Conclusão e recompensas

    @Test
    public void c05_concluirNoPrazoEComAtrasoAplicaXpNivelEEnergiaDaTabela() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);

        // Estudo no prazo, dificuldade 5: +100 XP -> nível 2; Energia 100 +5 fica em 100 (máximo).
        int noPrazo = tarefas.criarTarefa(usuarioId, "No prazo", "", poo, agora.plusDays(1), 5, "Estudo");
        ResultadoRecompensa r1 = gamificacao.concluirTarefaComRecompensa(usuarioId, noPrazo, agora);
        assertEquals(100, r1.getXpGanho());
        assertTrue(r1.isSubiuNivel());
        assertProgresso(100, 2, 300, 100);

        // Estudo com atraso, dificuldade 4: 80 x 50% = +40 XP; Energia -15.
        int atrasada = tarefas.criarTarefa(usuarioId, "Atrasada", "", poo, agora.minusDays(2), 4, "Estudo");
        assertEquals(1, tarefas.atualizarStatusDasTarefas(usuarioId, agora));
        assertEquals(Status.ATRASADA, tarefas.buscarPorId(atrasada).getStatus());
        ResultadoRecompensa r2 = gamificacao.concluirTarefaComRecompensa(usuarioId, atrasada, agora);
        assertEquals(40, r2.getXpGanho());
        assertEquals(-15, r2.getVariacaoEnergia());
        assertProgresso(140, 2, 300, 85);

        // Lazer: 0 XP, Energia +10.
        int lazer = tarefas.criarTarefa(usuarioId, "Caminhada", "", null, agora.plusDays(1), 1, "Lazer");
        ResultadoRecompensa r3 = gamificacao.concluirTarefaComRecompensa(usuarioId, lazer, agora);
        assertEquals(0, r3.getXpGanho());
        assertEquals(10, r3.getVariacaoEnergia());
        assertProgresso(140, 2, 300, 95);

        // Concluída exatamente no prazo conta como no prazo.
        int limite = tarefas.criarTarefa(usuarioId, "No limite", "", poo, agora, 1, "Estudo");
        assertEquals(20, gamificacao.concluirTarefaComRecompensa(usuarioId, limite, agora).getXpGanho());
        assertProgresso(160, 2, 300, 100);

        Tarefa concluida = tarefas.buscarPorId(atrasada);
        assertEquals(Status.CONCLUIDA, concluida.getStatus());
        assertEquals(agora, concluida.getDataConclusao());
        assertTrue(concluida.recompensaFoiAplicada());
    }

    @Test
    public void c06_energiaNuncaFicaNegativaENivelSobeVariasVezes() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        for (int i = 0; i < 8; i++) { // 8 x -15 a partir de 100 -> 0 (sem negativo)
            int id = tarefas.criarTarefa(usuarioId, "Atraso " + i, "", poo, agora.minusDays(1), 5, "Estudo");
            gamificacao.concluirTarefaComRecompensa(usuarioId, id, agora);
        }
        // 8 x 50 XP = 400 XP -> nível 3 (limites 100, 300, 600).
        assertProgresso(400, 3, 600, 0);
    }

    @Test
    public void c07_recompensaDaTarefaNaoEConcedidaDuasVezes() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        int id = tarefas.criarTarefa(usuarioId, "Uma vez", "", poo, agora.plusDays(1), 3, "Estudo");
        gamificacao.concluirTarefaComRecompensa(usuarioId, id, agora);
        assertProgresso(60, 1, 100, 100);

        assertMensagem(() -> gamificacao.concluirTarefaComRecompensa(usuarioId, id, agora), "já foi concluída");
        assertMensagem(() -> gamificacao.aplicarRecompensaTarefa(usuarioId, id), "já");
        // Recarregada do banco por novos objetos (como ao reabrir o programa): continua bloqueada.
        GamificacaoController outraInstancia = new GamificacaoController(new UsuarioDAO(), new TarefaDAO(), new TransacaoJDBC());
        assertMensagem(() -> outraInstancia.aplicarRecompensaTarefa(usuarioId, id), "já");
        assertProgresso(60, 1, 100, 100);

        // Tarefa concluída não pode ter prazo/dificuldade/categoria alterados.
        assertMensagem(() -> tarefas.alterarTarefa(id, "Uma vez", "", poo, agora.plusDays(5), 3, "Estudo"), "concluída");
        // Tarefa aberta não gera recompensa.
        int aberta = tarefas.criarTarefa(usuarioId, "Aberta", "", poo, agora.plusDays(1), 3, "Estudo");
        assertMensagem(() -> gamificacao.aplicarRecompensaTarefa(usuarioId, aberta), "conclu");
        assertProgresso(60, 1, 100, 100);
    }

    @Test
    public void c08_conclusaoEhAtomicaQuandoARecompensaFalha() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        int id = tarefas.criarTarefa(usuarioId, "Atômica", "", poo, agora.plusDays(1), 3, "Estudo");
        // Usuário inexistente: a recompensa falha depois de a tarefa ser marcada como concluída.
        assertTrue(falha(() -> gamificacao.concluirTarefaComRecompensa(Integer.MAX_VALUE, id, agora))
                instanceof RecursoNaoEncontradoException);
        Tarefa t = tarefas.buscarPorId(id);
        assertEquals("Rollback: a tarefa não pode ficar concluída sem recompensa", Status.PENDENTE, t.getStatus());
        assertNull(t.getDataConclusao());
        assertFalse(t.recompensaFoiAplicada());
        // Depois do rollback, a conclusão normal funciona.
        assertEquals(60, gamificacao.concluirTarefaComRecompensa(usuarioId, id, agora).getXpGanho());
    }

    // ----------------------------------------------------------- Sessões de foco

    @Test
    public void c09_sessoesDeFocoConvertemUmXpPorMinutoUmaVez() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        int id = tarefas.criarTarefa(usuarioId, "Estudar", "", poo, agora.plusDays(1), 2, "Estudo");

        ResultadoRecompensa r = sessoes.registrarSessaoEConverterXp(usuarioId, id, agora.minusMinutes(25), 25);
        assertEquals(25, r.getXpGanho());
        assertEquals("Sessão de foco não altera Energia", 0, r.getVariacaoEnergia());
        sessoes.registrarPomodoroPadrao(usuarioId, id); // 25 min padrão
        sessoes.registrarSessaoEConverterXp(usuarioId, id, agora.minusMinutes(240), 240);
        assertProgresso(290, 2, 300, 100);

        List<SessaoFoco> daTarefa = sessoes.listarPorTarefa(id);
        assertEquals(3, daTarefa.size());
        for (SessaoFoco s : daTarefa) {
            assertTrue(s.recompensaFoiAplicada());
        }
        // Sessão recarregada do banco não pode render XP de novo.
        assertMensagem(() -> gamificacao.aplicarRecompensaSessaoFoco(usuarioId, daTarefa.get(0)), "já");
        assertProgresso(290, 2, 300, 100);

        assertEquals(3, sessoes.listarPorUsuarioEPeriodo(usuarioId, agora.minusDays(1), agora.plusMinutes(1)).size());
        assertEquals(0, sessoes.listarPorUsuarioEPeriodo(usuarioId, agora.minusDays(30), agora.minusDays(2)).size());
    }

    @Test
    public void c10_sessaoDeFocoRejeitaEntradasInvalidasSemConcederXp() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        int id = tarefas.criarTarefa(usuarioId, "Estudar", "", poo, agora.plusDays(1), 2, "Estudo");
        assertMensagem(() -> sessoes.registrarSessaoEConverterXp(usuarioId, id, agora, 0), "Duração");
        assertMensagem(() -> sessoes.registrarSessaoEConverterXp(usuarioId, id, agora, 241), "Duração");
        assertMensagem(() -> sessoes.registrarSessaoEConverterXp(usuarioId, id, null, 25), "início");
        assertTrue(falha(() -> sessoes.registrarSessaoEConverterXp(usuarioId, Integer.MAX_VALUE, agora, 25))
                instanceof RecursoNaoEncontradoException);
        // Usuário inexistente: a transação desfaz a sessão.
        assertTrue(falha(() -> sessoes.registrarSessaoEConverterXp(Integer.MAX_VALUE, id, agora, 25))
                instanceof RecursoNaoEncontradoException);
        assertTrue(sessoes.listarPorTarefa(id).isEmpty());
        assertProgresso(0, 1, 100, 100);
    }

    // ----------------------------------------------------- Filtros e consultas

    @Test
    public void c11_filtrosRefletemAsAlteracoesGravadas() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        int bd = disciplinas.cadastrarDisciplina(usuarioId, "BD", "Prof", 60, 3);
        int a = tarefas.criarTarefa(usuarioId, "A", "", poo, agora.plusDays(1), 1, "Estudo");
        int b = tarefas.criarTarefa(usuarioId, "B", "", bd, agora.minusDays(1), 1, "Estudo");
        tarefas.criarTarefa(usuarioId, "C", "", null, agora.plusDays(2), 1, "Lazer");
        tarefas.atualizarStatusDasTarefas(usuarioId, agora);

        assertTitulos(tarefas.filtrar(usuarioId, poo, null), "A");
        assertTitulos(tarefas.filtrar(usuarioId, null, Status.ATRASADA), "B");
        assertTitulos(tarefas.filtrar(usuarioId, null, Status.PENDENTE), "A", "C");
        assertTitulos(tarefas.filtrar(usuarioId, bd, Status.PENDENTE));

        // Mudanças gravadas alteram o resultado dos filtros.
        tarefas.alterarTarefa(a, "A", "", bd, agora.plusDays(1), 1, "Estudo");
        gamificacao.concluirTarefaComRecompensa(usuarioId, b, agora);
        assertTitulos(tarefas.filtrar(usuarioId, poo, null));
        assertTitulos(tarefas.filtrar(usuarioId, bd, null), "A", "B");
        assertTitulos(tarefas.filtrar(usuarioId, null, Status.ATRASADA));
        assertTitulos(tarefas.filtrar(usuarioId, null, Status.CONCLUIDA), "B");
        // Ordem: abertas por prazo, concluídas por último.
        assertTitulos(tarefas.filtrar(usuarioId, null, null), "A", "C", "B");
    }

    // ------------------------------------------- Persistência e falhas de banco

    @Test
    public void c12_dadosPersistemAposFecharEReabrirAConexao() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        int id = tarefas.criarTarefa(usuarioId, "Persistente", "Texto com acentuação: ção", poo,
                LocalDateTime.of(2099, 12, 20, 23, 59), 5, "Estudo");
        tarefas.anexarEvidencia(id, "https://exemplo.org/x");
        gamificacao.concluirTarefaComRecompensa(usuarioId, id, agora);
        sessoes.registrarSessaoEConverterXp(usuarioId, id, agora.minusMinutes(30), 30);

        // Simula fechar o programa: fecha a conexão e descarta as instâncias.
        Conexao.getInstancia().fecharConexao();
        TarefaController tarefasNovas = new TarefaController(new TarefaDAO(), new DisciplinaDAO());
        UsuarioController usuariosNovos = new UsuarioController(new UsuarioDAO());
        SessaoFocoController sessoesNovas = new SessaoFocoController(new SessaoFocoDAO(), new TarefaDAO(),
                new GamificacaoController(new UsuarioDAO(), new TarefaDAO(), new TransacaoJDBC()), new TransacaoJDBC());

        Tarefa t = tarefasNovas.buscarPorId(id);
        assertEquals("Texto com acentuação: ção", t.getDescricao());
        assertEquals(LocalDateTime.of(2099, 12, 20, 23, 59), t.getDataLimite());
        assertEquals(agora, t.getDataConclusao());
        assertEquals("https://exemplo.org/x", t.getEvidenciaString());
        assertTrue(t.recompensaFoiAplicada());
        ProgressoUsuario p = usuariosNovos.consultarProgresso(usuarioId);
        assertEquals(130, p.getXpTotal());
        assertEquals(2, p.getNivel());
        assertEquals(100, p.getEnergiaAtual());
        assertEquals(30, sessoesNovas.listarPorTarefa(id).get(0).getDuracaoMinutos());
    }

    @Test
    public void c13_bancoIndisponivelGeraMensagemSemDetalhesSensiveisERecupera() {
        Conexao.getInstancia().fecharConexao();
        configurarUrl("jdbc:mysql://127.0.0.1:1/studyquest?connectTimeout=2000");
        RuntimeException erro = falha(() -> usuarios.listarUsuarios());
        assertTrue(erro instanceof StudyQuestException);
        String msg = erro.getMessage();
        assertTrue(msg, msg.contains("Não foi possível conectar"));
        assertFalse("Mensagem não deve expor URL", msg.contains("jdbc:"));
        assertFalse("Mensagem não deve expor host/porta", msg.contains("127.0.0.1"));
        assertFalse("Mensagem não deve expor usuário", msg.contains("root"));
        assertFalse(Conexao.getInstancia().testarConexao());

        // Banco volta: a próxima operação reconecta sozinha.
        configurarUrl(urlTeste);
        assertNotNull(usuarios.buscarPorId(usuarioId));
    }

    @Test
    public void c14_conexaoDerrubadaNoMeioDoUsoERecuperadaNaProximaOperacao() throws SQLException {
        assertNotNull(usuarios.buscarPorId(usuarioId));
        long idSessao;
        try (Statement st = Conexao.getInstancia().getConexao().createStatement();
             ResultSet rs = st.executeQuery("SELECT CONNECTION_ID()")) {
            rs.next();
            idSessao = rs.getLong(1);
        }
        // Outra conexão derruba a do sistema, como uma queda do servidor ou da rede.
        try (Connection admin = DriverManager.getConnection(urlTeste,
                valorOuPadrao("STUDYQUEST_TEST_DB_USER", "root"), valorOuPadrao("STUDYQUEST_TEST_DB_PASSWORD", ""));
             Statement st = admin.createStatement()) {
            st.execute("KILL " + idSessao);
        }
        // Após a queda, a operação seguinte deve funcionar (reconexão), sem exigir reiniciar o programa.
        assertEquals("Estudante Cenário", usuarios.buscarPorId(usuarioId).getNome());
    }

    @Test
    public void c15_perfilEditaValidaEExcluiRespeitandoVinculos() {
        usuarios.editarPerfil(usuarioId, "Nome Novo");
        assertEquals("Nome Novo", usuarios.consultarProgresso(usuarioId).getNome());
        assertMensagem(() -> usuarios.editarPerfil(usuarioId, "  "), "Nome");
        assertMensagem(() -> usuarios.cadastrarUsuario(""), "Nome");
        assertMensagem(() -> usuarios.editarPerfil(usuarioId, repetir('n', 101)), "maior que o permitido");
        assertEquals("Edição inválida não altera o banco", "Nome Novo", usuarios.consultarProgresso(usuarioId).getNome());
        assertTrue(falha(() -> usuarios.editarPerfil(Integer.MAX_VALUE, "X")) instanceof RecursoNaoEncontradoException);
        assertTrue(falha(() -> usuarios.consultarProgresso(Integer.MAX_VALUE)) instanceof RecursoNaoEncontradoException);

        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        assertMensagem(() -> usuarios.excluirUsuario(usuarioId), "disciplinas ou tarefas");
        disciplinas.excluirDisciplina(poo);
        usuarios.excluirUsuario(usuarioId);
        assertTrue(falha(() -> usuarios.buscarPorId(usuarioId)) instanceof RecursoNaoEncontradoException);
    }

    // ------------------------------------------------- Filtro por período (datas)

    @Test
    public void c16_filtroPorDatasIncluiOsDiasInteirosERecusaIntervaloInvertido() {
        int poo = disciplinas.cadastrarDisciplina(usuarioId, "POO", "Prof", 60, 2);
        int id = tarefas.criarTarefa(usuarioId, "Período", "", poo, agora.plusDays(1), 2, "Estudo");
        LocalDate dia = LocalDate.of(2026, 11, 10);
        sessoes.registrarSessaoEConverterXp(usuarioId, id, dia.atStartOfDay(), 10);              // 10/11 00:00
        sessoes.registrarSessaoEConverterXp(usuarioId, id, dia.plusDays(2).atTime(23, 59), 10);  // 12/11 23:59
        sessoes.registrarSessaoEConverterXp(usuarioId, id, dia.plusDays(3).atStartOfDay(), 10);  // 13/11 00:00
        sessoes.registrarSessaoEConverterXp(usuarioId, id, dia.minusDays(1).atTime(23, 59), 10); // 09/11 23:59

        // De 10/11 a 12/11: os dois dias das pontas entram inteiros; 09/11 e 13/11 ficam fora.
        List<SessaoFoco> periodo = sessoes.listarPorUsuarioEDatas(usuarioId, dia, dia.plusDays(2));
        assertEquals(2, periodo.size());
        assertEquals("Mais recente primeiro", dia.plusDays(2).atTime(23, 59), periodo.get(0).getDataHoraInicio());
        assertEquals(dia.atStartOfDay(), periodo.get(1).getDataHoraInicio());
        // Um único dia.
        assertEquals(1, sessoes.listarPorUsuarioEDatas(usuarioId, dia.plusDays(3), dia.plusDays(3)).size());
        // Mudar as datas muda o resultado consultado no banco.
        assertEquals(4, sessoes.listarPorUsuarioEDatas(usuarioId, dia.minusDays(1), dia.plusDays(3)).size());
        assertEquals(0, sessoes.listarPorUsuarioEDatas(usuarioId, dia.plusDays(4), dia.plusDays(30)).size());

        assertMensagem(() -> sessoes.listarPorUsuarioEDatas(usuarioId, dia.plusDays(2), dia), "anterior");
        assertMensagem(() -> sessoes.listarPorUsuarioEDatas(usuarioId, null, dia), "data inicial");
        assertMensagem(() -> sessoes.listarPorUsuarioEDatas(usuarioId, dia, null), "data final");
        assertProgresso(40, 1, 100, 100); // consultar não altera XP
    }

    // --------------------------------------------------------------- Auxiliares

    private void assertProgresso(int xp, int nivel, int limite, int energia) {
        ProgressoUsuario p = usuarios.consultarProgresso(usuarioId);
        assertEquals("XP", xp, p.getXpTotal());
        assertEquals("Nível", nivel, p.getNivel());
        assertEquals("Limite do próximo nível", limite, p.getLimiteXpProximoNivel());
        assertEquals("Energia", energia, p.getEnergiaAtual());
    }

    private static void assertTitulos(List<Tarefa> lista, String... titulos) {
        List<String> obtidos = new ArrayList<>();
        for (Tarefa t : lista) {
            obtidos.add(t.getTitulo());
        }
        assertEquals(java.util.Arrays.asList(titulos), obtidos);
    }

    private static void assertMensagem(Runnable acao, String trecho) {
        RuntimeException erro = falha(acao);
        assertTrue("Esperava exceção de regra/persistência, veio " + erro.getClass().getSimpleName(),
                erro instanceof RegraNegocioException || erro instanceof StudyQuestException);
        assertTrue("Mensagem \"" + erro.getMessage() + "\" deveria conter \"" + trecho + "\"",
                erro.getMessage() != null && erro.getMessage().contains(trecho));
    }

    private static RuntimeException falha(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            return e;
        }
        fail("Era esperada uma exceção.");
        return null;
    }

    private int novoUsuario(String nome) {
        int id = usuarios.cadastrarUsuario(nome);
        usuariosCriados.add(id);
        return id;
    }

    private static String repetir(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    private static void configurarUrl(String url) {
        System.setProperty("studyquest.db.url", url);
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
