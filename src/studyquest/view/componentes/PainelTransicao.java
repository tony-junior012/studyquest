package studyquest.view.componentes;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Contêiner que mostra o conteúdo novo com um esmaecimento curto e um
 * deslocamento de poucos pixels para cima, dando continuidade à troca de
 * telas. Só afeta o desenho: cliques e teclado funcionam durante a transição.
 */
public class PainelTransicao extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int DESLOCAMENTO = 6;

    private float progresso = 1f;
    private Timer animacao;

    public PainelTransicao(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    /** Reinicia a transição de entrada (chamar logo após trocar o conteúdo). */
    public void entrar() {
        entrar(0);
    }

    /** Entrada com atraso, para várias áreas surgirem em sequência (escalonadas). */
    public void entrar(int atrasoMs) {
        if (animacao != null) {
            animacao.stop();
        }
        Movimento.animarDepois(atrasoMs, Movimento.CURTA + 80, t -> {
            progresso = (float) t;
            repaint();
        }, null);
    }

    @Override
    public void paint(Graphics g) {
        if (progresso >= 1f) {
            super.paint(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, progresso)));
        g2.translate(0, Math.round(DESLOCAMENTO * (1 - progresso)));
        super.paint(g2);
        g2.dispose();
    }
}
