package studyquest.view.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import studyquest.view.Tema;

/**
 * Faixa de mensagem (sucesso, erro ou informação) exibida no topo da área de
 * conteúdo ou de um diálogo. Mensagens de sucesso somem sozinhas; erros
 * ficam até o usuário fechar ou agir de novo.
 */
public class Aviso extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int DURACAO_SUCESSO_MS = 6000;

    /** Tipo da mensagem. */
    public enum Tipo { SUCESSO, ERRO, INFORMACAO }

    private final JLabel texto = new JLabel();
    private final Timer temporizador;
    private Color fundo = Tema.SUCESSO_SUAVE;
    private Color destaque = Tema.SUCESSO;
    private float opacidade = 1f;

    public Aviso() {
        super(new BorderLayout(8, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 8));
        texto.setFont(Tema.corpo());
        add(texto, BorderLayout.CENTER);
        Botao fechar = new Botao("Fechar", Botao.Estilo.DISCRETO);
        fechar.setToolTipText("Fechar mensagem");
        fechar.addActionListener(e -> ocultar());
        add(fechar, BorderLayout.EAST);
        temporizador = new Timer(DURACAO_SUCESSO_MS, e -> ocultar());
        temporizador.setRepeats(false);
        setVisible(false);
    }

    /** Mostra a mensagem com a cor do tipo informado. */
    public void mostrar(Tipo tipo, String mensagem) {
        switch (tipo) {
            case ERRO:
                fundo = Tema.PERIGO_SUAVE;
                destaque = Tema.PERIGO;
                break;
            case INFORMACAO:
                fundo = Tema.ALERTA_SUAVE;
                destaque = Tema.ALERTA;
                break;
            default:
                fundo = Tema.SUCESSO_SUAVE;
                destaque = Tema.SUCESSO;
        }
        texto.setForeground(Tema.TEXTO);
        // Largura livre ao lado do botão "Fechar"; sem ela o texto longo ficaria cortado.
        int largura = getParent() == null ? 0 : getParent().getWidth() - 130;
        boolean longo = largura > 0 && texto.getFontMetrics(texto.getFont()).stringWidth(mensagem) > largura;
        texto.setText(longo ? Formulario.quebrar(escapar(mensagem), largura)
                : "<html>" + escapar(mensagem) + "</html>");
        getAccessibleContext().setAccessibleName(mensagem);
        if (!isVisible()) {
            // Surge com um esmaecimento curto; a mensagem já está definida (resultado confirmado).
            Movimento.animar(Movimento.CURTA, t -> {
                opacidade = (float) t;
                repaint();
            }, null);
        }
        setVisible(true);
        revalidate();
        repaint();
        temporizador.stop();
        if (tipo == Tipo.SUCESSO) {
            temporizador.start();
        }
    }

    public void ocultar() {
        temporizador.stop();
        setVisible(false);
        if (getParent() != null) {
            getParent().revalidate();
        }
    }

    @Override
    public void paint(Graphics g) {
        if (opacidade >= 1f) {
            super.paint(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(java.awt.AlphaComposite.SrcOver.derive(Math.max(0f, opacidade)));
        super.paint(g2);
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fundo);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.setColor(destaque);
        g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
        g2.dispose();
    }

    /** Evita que texto vindo de dados seja interpretado como HTML. */
    public static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
