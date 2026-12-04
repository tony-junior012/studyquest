package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Ícones de linha da navegação, desenhados em vetor numa grade de 20 x 20
 * com o mesmo traço (1,7 px, pontas arredondadas). Sem imagens externas.
 */
public final class Icones {

    private static final int TAMANHO = 20;

    /** Figura disponível. */
    public enum Figura { PAINEL, MISSOES, DISCIPLINAS, FOCO, PERFIL, TROCAR }

    private Icones() {
        // Classe utilitária: não deve ser instanciada.
    }

    public static Icon de(final Figura figura, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                desenhar(g2, figura);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return TAMANHO;
            }

            @Override
            public int getIconHeight() {
                return TAMANHO;
            }
        };
    }

    private static void desenhar(Graphics2D g, Figura figura) {
        switch (figura) {
            case PAINEL:
                g.draw(new RoundRectangle2D.Double(3, 3, 6, 8, 2, 2));
                g.draw(new RoundRectangle2D.Double(11, 3, 6, 5, 2, 2));
                g.draw(new RoundRectangle2D.Double(3, 13, 6, 4, 2, 2));
                g.draw(new RoundRectangle2D.Double(11, 10, 6, 7, 2, 2));
                break;
            case MISSOES:
                Path2D marca = new Path2D.Double();
                marca.moveTo(3, 6);
                marca.lineTo(5, 8);
                marca.lineTo(8, 4);
                g.draw(marca);
                g.draw(new Line2D.Double(11, 6, 17, 6));
                g.draw(new Ellipse2D.Double(3.5, 12.5, 4, 4));
                g.draw(new Line2D.Double(11, 14.5, 17, 14.5));
                break;
            case DISCIPLINAS:
                Path2D livro = new Path2D.Double();
                livro.moveTo(10, 5);
                livro.curveTo(8, 3.5, 5, 3.5, 3, 4);
                livro.lineTo(3, 16);
                livro.curveTo(5, 15.5, 8, 15.5, 10, 17);
                livro.curveTo(12, 15.5, 15, 15.5, 17, 16);
                livro.lineTo(17, 4);
                livro.curveTo(15, 3.5, 12, 3.5, 10, 5);
                livro.closePath();
                g.draw(livro);
                g.draw(new Line2D.Double(10, 5, 10, 17));
                break;
            case FOCO:
                g.draw(new Arc2D.Double(3, 4, 14, 14, 0, 360, Arc2D.OPEN));
                g.draw(new Line2D.Double(10, 7.5, 10, 11));
                g.draw(new Line2D.Double(10, 11, 12.5, 12.5));
                g.draw(new Line2D.Double(8, 2, 12, 2));
                break;
            case PERFIL:
                g.draw(new Ellipse2D.Double(6.5, 3, 7, 7));
                Path2D ombros = new Path2D.Double();
                ombros.moveTo(3.5, 17.5);
                ombros.curveTo(4.5, 13, 15.5, 13, 16.5, 17.5);
                g.draw(ombros);
                break;
            default: // TROCAR
                Path2D seta = new Path2D.Double();
                seta.moveTo(4, 7);
                seta.lineTo(15, 7);
                seta.moveTo(12, 4);
                seta.lineTo(15, 7);
                seta.lineTo(12, 10);
                seta.moveTo(16, 13);
                seta.lineTo(5, 13);
                seta.moveTo(8, 10);
                seta.lineTo(5, 13);
                seta.lineTo(8, 16);
                g.draw(seta);
        }
    }
}
