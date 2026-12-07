package studyquest.view.componentes;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import studyquest.view.Tema;

/**
 * Monta formulários verticais: rótulo, campo e mensagem de erro logo abaixo
 * do campo. Campos obrigatórios recebem o sufixo " *" no rótulo.
 */
public class Formulario {

    private final JPanel painel = new JPanel(new GridBagLayout());
    private int linha;

    public Formulario() {
        painel.setOpaque(false);
    }

    /**
     * Acrescenta um campo e devolve o rótulo de erro associado a ele.
     *
     * @param rotulo      texto do rótulo
     * @param obrigatorio se o campo é obrigatório
     * @param campo       componente de entrada
     * @param ajuda       texto de ajuda em cinza (pode ser null)
     */
    public JLabel adicionar(String rotulo, boolean obrigatorio, JComponent campo, String ajuda) {
        adicionarCampo(rotulo, obrigatorio, campo, ajuda);
        JLabel erro = new JLabel(" ");
        erro.setFont(Tema.pequena());
        erro.setForeground(Tema.PERIGO);
        adicionarLinha(erro, new Insets(3, 0, 0, 0));
        return erro;
    }

    /**
     * Acrescenta um campo que não tem erro de validação próprio (ex.: escolhas
     * fechadas), sem reservar a linha da mensagem de erro.
     */
    public void adicionarSemErro(String rotulo, boolean obrigatorio, JComponent campo, String ajuda) {
        adicionarCampo(rotulo, obrigatorio, campo, ajuda);
        adicionarLinha(javax.swing.Box.createVerticalStrut(6), new Insets(0, 0, 0, 0));
    }

    private void adicionarCampo(String rotulo, boolean obrigatorio, JComponent campo, String ajuda) {
        JLabel titulo = new JLabel(rotulo + (obrigatorio ? " *" : ""));
        titulo.setFont(Tema.rotulo());
        titulo.setForeground(Tema.TEXTO);
        titulo.setLabelFor(campo);
        adicionarLinha(titulo, new Insets(linha == 0 ? 0 : 10, 0, 6, 0));
        adicionarLinha(campo, new Insets(0, 0, 0, 0));
        if (ajuda != null) {
            JLabel textoAjuda = new JLabel(ajuda);
            textoAjuda.setFont(Tema.pequena());
            textoAjuda.setForeground(Tema.TEXTO_SECUNDARIO);
            adicionarLinha(textoAjuda, new Insets(3, 0, 0, 0));
        }
    }

    /** Acrescenta um componente livre ocupando a largura toda. */
    public void adicionarLinha(Component componente, Insets margens) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = linha++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = margens;
        painel.add(componente, c);
    }

    public JPanel getPainel() {
        return painel;
    }

    /** Cria um campo de texto já com a borda do tema. */
    public static JTextField campoTexto(int colunas) {
        JTextField campo = new JTextField(colunas);
        BordaCampo.aplicar(campo);
        return campo;
    }

    /**
     * Texto em HTML que quebra linha na largura indicada, em pixels da tela. O
     * Swing amplia em 1,3 vez as medidas "px" do HTML; a divisão compensa isso.
     */
    public static String quebrar(String conteudoHtml, int largura) {
        return "<html><div style='width:" + Math.round(largura / 1.3f) + "px'>" + conteudoHtml + "</div></html>";
    }

    /** Mostra ou limpa o erro de um campo (texto abaixo e borda vermelha). */
    public static void erro(JComponent campo, JLabel rotuloErro, String mensagem) {
        boolean temErro = mensagem != null;
        String texto = temErro ? mensagem : " ";
        int largura = rotuloErro.getWidth();
        if (largura > 0 && rotuloErro.getFontMetrics(rotuloErro.getFont()).stringWidth(texto) > largura) {
            texto = quebrar(Aviso.escapar(texto), largura);
        }
        rotuloErro.setText(texto);
        BordaCampo.definirErro(campo, temErro);
        Dialogo.ajustarAltura(javax.swing.SwingUtilities.getWindowAncestor(campo));
    }

    /** Rótulo de título de seção. */
    public static JLabel titulo(String texto, java.awt.Font fonte) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(fonte);
        rotulo.setForeground(Tema.TEXTO);
        return rotulo;
    }

    /** Rótulo de texto secundário. */
    public static JLabel secundario(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.pequena());
        rotulo.setForeground(Tema.TEXTO_SECUNDARIO);
        return rotulo;
    }

    /**
     * Cabeçalho de uma tela: título, descrição curta e ações alinhadas à
     * direita.
     */
    public static JPanel cabecalho(String tituloTexto, String descricao, java.awt.Component... acoes) {
        JPanel textos = new JPanel(new java.awt.BorderLayout(0, 4));
        textos.setOpaque(false);
        textos.add(titulo(tituloTexto, studyquest.view.Tema.titulo()), java.awt.BorderLayout.NORTH);
        if (descricao != null) {
            JLabel d = secundario(descricao);
            d.setFont(studyquest.view.Tema.corpo());
            textos.add(d, java.awt.BorderLayout.CENTER);
        }
        JPanel botoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        for (java.awt.Component acao : acoes) {
            botoes.add(acao);
        }
        JPanel cabecalho = new JPanel(new java.awt.BorderLayout(16, 0));
        cabecalho.setOpaque(false);
        cabecalho.add(textos, java.awt.BorderLayout.CENTER);
        cabecalho.add(botoes, java.awt.BorderLayout.EAST);
        return cabecalho;
    }

    /**
     * Texto corrido que quebra linha conforme a largura disponível (ao
     * contrário de um JLabel, que corta o texto).
     */
    public static javax.swing.JTextArea paragrafo(String texto) {
        javax.swing.JTextArea area = new javax.swing.JTextArea(texto);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setFont(studyquest.view.Tema.corpo());
        area.setForeground(studyquest.view.Tema.TEXTO_SECUNDARIO);
        return area;
    }

    /** Borda interna padrão das superfícies brancas. */
    public static javax.swing.border.Border bordaSuperficie() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.LINHA),
                BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }
}
