package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import javax.swing.JComponent;
import javax.swing.Timer;
import studyquest.view.Tema;

/**
 * Arco girando, discreto, para consultas que demoram. Com as animações
 * reduzidas, fica parado (o texto "Carregando…" continua indicando o estado).
 */
public class IndicadorCarregamento extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int LADO = 26;

    private final Timer giro = new Timer(30, e -> avancar());
    private double angulo;

    public IndicadorCarregamento() {
        setPreferredSize(new Dimension(LADO, LADO));
        setMaximumSize(new Dimension(LADO, LADO));
        // O texto "Carregando…" ao lado já informa o estado a leitores de tela.
    }

    public void iniciar() {
        setVisible(true);
        if (Movimento.ativo()) {
            giro.start();
        }
    }

    public void parar() {
        giro.stop();
        setVisible(false);
    }

    private void avancar() {
        if (!isShowing()) {
            return;
        }
        angulo = (angulo + 9) % 360;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int x = (getWidth() - LADO) / 2 + 2;
        int lado = LADO - 4;
        g2.setColor(Tema.MARCA_SUAVE);
        g2.drawOval(x, 2, lado, lado);
        g2.setColor(Tema.MARCA);
        g2.draw(new Arc2D.Double(x, 2, lado, lado, -angulo, 100, Arc2D.OPEN));
        g2.dispose();
    }
}
