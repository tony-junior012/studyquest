package studyquest.view.componentes;

import java.awt.CardLayout;
import java.awt.Component;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import studyquest.view.Tema;

/**
 * Alterna entre os estados de uma área de listagem: conteúdo, carregando,
 * vazio (com orientação e ação opcional) e erro.
 */
public class EstadoLista {

    private static final String CONTEUDO = "conteudo";
    private static final String MENSAGEM = "mensagem";

    private final CardLayout cartoes = new CardLayout();
    private final JPanel painel = new JPanel(cartoes);
    private final JLabel titulo = new JLabel("", SwingConstants.CENTER);
    private final JLabel descricao = new JLabel("", SwingConstants.CENTER);
    private final JPanel acao = new JPanel();
    private final IndicadorCarregamento indicador = new IndicadorCarregamento();
    private final Ilustracao ilustracao = new Ilustracao();
    /** Atraso antes de mostrar "Carregando…": consultas rápidas não piscam a tela. */
    private final javax.swing.Timer atrasoCarregando;

    public EstadoLista(JComponent conteudo) {
        painel.setOpaque(false);
        painel.add(conteudo, CONTEUDO);

        JPanel coluna = new JPanel();
        coluna.setOpaque(false);
        coluna.setLayout(new BoxLayout(coluna, BoxLayout.Y_AXIS));
        titulo.setFont(Tema.subtitulo());
        titulo.setForeground(Tema.TEXTO);
        descricao.setFont(Tema.corpo());
        descricao.setForeground(Tema.TEXTO_SECUNDARIO);
        acao.setOpaque(false);
        for (JComponent c : new JComponent[] {titulo, descricao, acao}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        indicador.setAlignmentX(Component.CENTER_ALIGNMENT);
        ilustracao.setAlignmentX(Component.CENTER_ALIGNMENT);
        coluna.add(ilustracao);
        coluna.add(indicador);
        coluna.add(Box.createVerticalStrut(10));
        coluna.add(titulo);
        coluna.add(Box.createVerticalStrut(6));
        coluna.add(descricao);
        coluna.add(Box.createVerticalStrut(14));
        coluna.add(acao);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(Tema.SUPERFICIE);
        centro.setBorder(javax.swing.BorderFactory.createLineBorder(Tema.LINHA));
        centro.add(coluna);
        painel.add(centro, MENSAGEM);
        atrasoCarregando = new javax.swing.Timer(250, e -> {
            mostrarMensagem("Carregando…", "Buscando os dados no banco.", null, Tema.TEXTO_SECUNDARIO);
            ilustracao.esconder();
            indicador.iniciar();
        });
        atrasoCarregando.setRepeats(false);
        indicador.setVisible(false);
        ilustracao.setVisible(false);
    }

    public JPanel getPainel() {
        return painel;
    }

    public void mostrarConteudo() {
        pararCarregando();
        cartoes.show(painel, CONTEUDO);
    }

    /**
     * Indica uma consulta em andamento. O aviso só aparece se a consulta
     * passar de 250 ms; até lá o conteúdo anterior continua na tela.
     */
    public void mostrarCarregando() {
        if (!atrasoCarregando.isRunning()) {
            atrasoCarregando.start();
        }
    }

    private void pararCarregando() {
        atrasoCarregando.stop();
        indicador.parar();
    }

    /** Estado vazio com orientação do que fazer a seguir. */
    public void mostrarVazio(String tituloTexto, String descricaoTexto, Botao botaoAcao) {
        mostrarMensagem(tituloTexto, descricaoTexto, botaoAcao, Tema.TEXTO);
        ilustracao.mostrar(Ilustracao.Tipo.VAZIO);
    }

    public void mostrarErro(String mensagem, Botao tentarNovamente) {
        mostrarMensagem("Não foi possível carregar", mensagem, tentarNovamente, Tema.PERIGO);
        ilustracao.mostrar(Ilustracao.Tipo.ERRO);
    }

    private void mostrarMensagem(String tituloTexto, String descricaoTexto, Botao botaoAcao, java.awt.Color corTitulo) {
        if (!"Carregando…".equals(tituloTexto)) {
            pararCarregando();
        }
        titulo.setText(tituloTexto);
        titulo.setForeground(corTitulo);
        descricao.setText("<html><div style='text-align:center;width:360px'>"
                + Aviso.escapar(descricaoTexto) + "</div></html>");
        acao.removeAll();
        if (botaoAcao != null) {
            acao.add(botaoAcao);
        }
        acao.revalidate();
        cartoes.show(painel, MENSAGEM);
    }
}
