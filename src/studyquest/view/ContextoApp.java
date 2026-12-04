package studyquest.view;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;
import studyquest.controller.DisciplinaController;
import studyquest.controller.GamificacaoController;
import studyquest.controller.SessaoFocoController;
import studyquest.controller.TarefaController;
import studyquest.controller.UsuarioController;
import studyquest.dao.DisciplinaDAO;
import studyquest.dao.SessaoFocoDAO;
import studyquest.dao.TarefaDAO;
import studyquest.dao.TransacaoJDBC;
import studyquest.dao.UsuarioDAO;
import studyquest.util.Conexao;

/**
 * Liga a View aos controllers reais (que usam os DAOs JDBC) e executa o
 * acesso ao banco fora da Event Dispatch Thread.
 *
 * <p>Todas as operações de banco passam por uma única thread de trabalho:
 * a conexão do Singleton é compartilhada e as transações não podem se
 * misturar. Os resultados voltam para a EDT, onde a tela é atualizada.</p>
 */
public class ContextoApp {

    private final UsuarioController usuarios;
    private final DisciplinaController disciplinas;
    private final TarefaController tarefas;
    private final GamificacaoController gamificacao;
    private final SessaoFocoController sessoes;

    private final ExecutorService banco = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "studyquest-banco");
        t.setDaemon(true);
        return t;
    });

    private Integer usuarioId;
    private String usuarioNome;

    public ContextoApp() {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
        TarefaDAO tarefaDAO = new TarefaDAO();
        SessaoFocoDAO sessaoDAO = new SessaoFocoDAO();
        TransacaoJDBC transacao = new TransacaoJDBC();
        usuarios = new UsuarioController(usuarioDAO);
        disciplinas = new DisciplinaController(disciplinaDAO, usuarioDAO);
        tarefas = new TarefaController(tarefaDAO, disciplinaDAO);
        gamificacao = new GamificacaoController(usuarioDAO, tarefaDAO, transacao);
        sessoes = new SessaoFocoController(sessaoDAO, tarefaDAO, gamificacao, transacao);
    }

    /**
     * Executa a operação na thread do banco e entrega o resultado (ou o erro)
     * na thread da interface.
     */
    public <T> void executar(Supplier<T> operacao, Consumer<T> aoConcluir, Consumer<Throwable> aoFalhar) {
        banco.submit(() -> {
            try {
                T resultado = operacao.get();
                SwingUtilities.invokeLater(() -> aoConcluir.accept(resultado));
            } catch (Throwable erro) {
                SwingUtilities.invokeLater(() -> aoFalhar.accept(erro));
            }
        });
    }

    /** Encerra a thread de banco e a conexão (ao fechar a aplicação). */
    public void encerrar() {
        banco.shutdown();
        try {
            banco.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Conexao.getInstancia().fecharConexao();
    }

    public void definirUsuario(int id, String nome) {
        this.usuarioId = id;
        this.usuarioNome = nome;
    }

    public void limparUsuario() {
        this.usuarioId = null;
        this.usuarioNome = null;
    }

    /** ID do estudante em uso (sempre definido depois da tela de entrada). */
    public int getUsuarioId() {
        if (usuarioId == null) {
            throw new IllegalStateException("Nenhum estudante selecionado.");
        }
        return usuarioId;
    }

    public String getUsuarioNome() {
        return usuarioNome;
    }

    public void atualizarNomeUsuario(String nome) {
        this.usuarioNome = nome;
    }

    public UsuarioController usuarios() {
        return usuarios;
    }

    public DisciplinaController disciplinas() {
        return disciplinas;
    }

    public TarefaController tarefas() {
        return tarefas;
    }

    public GamificacaoController gamificacao() {
        return gamificacao;
    }

    public SessaoFocoController sessoes() {
        return sessoes;
    }
}
