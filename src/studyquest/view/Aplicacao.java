package studyquest.view;

import javax.swing.SwingUtilities;
import studyquest.model.Usuario;

/**
 * Ponto de entrada da interface gráfica do StudyQuest.
 *
 * <p>Abre a tela de entrada (escolha do perfil) e, depois dela, a janela
 * principal. "Trocar estudante" fecha a janela principal e volta à entrada.
 * O {@code studyquest.Main} continua disponível como demonstração em console.</p>
 */
public final class Aplicacao {

    private final ContextoApp contexto = new ContextoApp();
    private TelaEntrada entrada;

    private Aplicacao() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.instalar();
            new Aplicacao().iniciar();
        });
    }

    private void iniciar() {
        entrada = new TelaEntrada(contexto, this::abrirPrincipal);
        entrada.exibir();
    }

    private void abrirPrincipal(Usuario usuario) {
        contexto.definirUsuario(usuario.getId(), usuario.getNome());
        JanelaPrincipal principal = new JanelaPrincipal(contexto, this::voltarParaEntrada);
        principal.exibir();
        entrada.getJanela().dispose();
    }

    private void voltarParaEntrada(String mensagem) {
        contexto.limparUsuario();
        entrada = new TelaEntrada(contexto, this::abrirPrincipal);
        entrada.exibir();
        if (mensagem != null) {
            entrada.mostrarSucesso(mensagem);
        }
    }
}
