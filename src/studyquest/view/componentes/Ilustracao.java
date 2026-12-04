package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.JComponent;
import javax.swing.Timer;
import studyquest.view.Tema;

/**
 * Pequena ilustração de traço para estados vazios e de erro, desenhada em
 * código (sem imagens). No estado vazio flutua devagar e a estrela cintila;
 * com as animações reduzidas fica parada.
 */
public class Ilustracao extends JComponent {

    private static final long serialVersionUID = 1L;

    /** Qual desenho mostrar. */
    public enum Tipo { VAZIO, ERRO }

    private final Timer flutuar = new Timer(33, e -> {
        if (isShowing()) {
            repaint();
        } else {
            ((Timer) e.getSource()).stop(); // saiu da tela: para de animar
        }
    });
    private Tipo tipo = Tipo.VAZIO;

    public Ilustracao() {
        setPreferredSize(new Dimension(96, 84));
        setMaximumSize(new Dimension(96, 84));
        setOpaque(false);
    }

    public void mostrar(Tipo novo) {
        tipo = novo;
        setVisible(true);
        if (novo == Tipo.VAZIO && Movimento.ativo()) {
            flutuar.start();
        } else {
            flutuar.stop();
        }
        repaint();
    }

    public void esconder() {
        flutuar.stop();
        setVisible(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double t = flutuar.isRunning() ? (System.currentTimeMillis() % 3200) / 3200.0 : 0;
        int cx = getWidth() / 2;
        if (tipo == Tipo.ERRO) {
            pintarErro(g2, cx);
        } else {
            pintarVazio(g2, cx, Math.sin(t * 2 * Math.PI), Math.abs(Math.sin(t * 2 * Math.PI * 2)));
        }
        g2.dispose();
    }

    private void pintarVazio(Graphics2D g2, int cx, double onda, double brilho) {
        // Sombra que encolhe quando a prancheta sobe.
        int dy = (int) Math.round(-4 * onda);
        g2.setColor(new Color(0, 0, 0, 18));
        int sombra = (int) (44 - 6 * onda);
        g2.fillOval(cx - sombra / 2, 74, sombra, 7);

        g2.translate(0, dy);
        // Prancheta
        g2.setColor(Tema.SUPERFICIE);
        g2.fillRoundRect(cx - 24, 14, 48, 56, 8, 8);
        g2.setColor(Tema.MARCA);
        g2.drawRoundRect(cx - 24, 14, 48, 56, 8, 8);
        g2.setColor(Tema.MARCA_SUAVE);
        g2.fillRoundRect(cx - 11, 9, 22, 10, 4, 4);
        g2.setColor(Tema.MARCA);
        g2.drawRoundRect(cx - 11, 9, 22, 10, 4, 4);
        // Linhas de "tarefa" com marcadores vazios
        for (int i = 0; i < 3; i++) {
            int y = 32 + i * 12;
            g2.setColor(Tema.LINHA_FORTE);
            g2.drawRoundRect(cx - 15, y - 4, 7, 7, 2, 2);
            g2.drawLine(cx - 3, y, cx + 14 - i * 5, y);
        }
        // Estrela âmbar que cintila
        double escala = 0.8 + 0.35 * brilho;
        g2.translate(cx + 26, 16);
        g2.scale(escala, escala);
        g2.setColor(Tema.XP);
        g2.fill(estrela(0, 0, 9, 4));
    }

    private void pintarErro(Graphics2D g2, int cx) {
        // Plugue desconectado, em tons de alerta.
        g2.setColor(Tema.PERIGO_SUAVE);
        g2.fillOval(cx - 34, 8, 68, 68);
        g2.setColor(Tema.PERIGO);
        g2.drawRoundRect(cx - 26, 34, 20, 16, 4, 4);
        g2.drawLine(cx - 22, 34, cx - 22, 28);
        g2.drawLine(cx - 12, 34, cx - 12, 28);
        g2.drawLine(cx - 6, 42, cx - 1, 42);
        g2.drawRoundRect(cx + 6, 34, 20, 16, 4, 4);
        g2.drawLine(cx + 26, 42, cx + 31, 42);
        g2.drawLine(cx - 2, 30, cx + 2, 24);
        g2.drawLine(cx + 3, 56, cx + 7, 50);
    }

    private static Path2D estrela(double cx, double cy, double externo, double interno) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 8; i++) {
            double r = i % 2 == 0 ? externo : interno;
            double a = Math.PI / 4 * i - Math.PI / 2;
            double x = cx + Math.cos(a) * r;
            double y = cy + Math.sin(a) * r;
            if (i == 0) {
                p.moveTo(x, y);
            } else {
                p.lineTo(x, y);
            }
        }
        p.closePath();
        return p;
    }
}
