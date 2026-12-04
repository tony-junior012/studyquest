package studyquest.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.Icon;

/**
 * Marca do StudyQuest. O símbolo é um "Q" formado por um anel de progresso
 * aberto, cuja cauda é uma escada de dois degraus (avanço por etapas) que
 * termina num marcador de missão. A mesma geometria está em
 * {@code recursos/marca/studyquest-simbolo.svg}; aqui ela é desenhada em
 * vetor, nítida em qualquer tamanho. Os PNG da janela ficam em
 * {@code recursos/marca/} e foram gerados a partir deste desenho.
 */
public final class Marca {

    /** Pasta (no classpath) dos ícones PNG da aplicação. */
    public static final String PASTA_RECURSOS = "/studyquest/view/recursos/marca/";
    private static final int[] TAMANHOS_ICONE = {16, 24, 32, 48, 64, 128, 256};

    private Marca() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * Desenha o símbolo num quadrado de lado {@code tamanho} a partir de (x, y).
     * Coordenadas de referência: grade de 64 x 64 (a mesma do SVG).
     */
    public static void pintarSimbolo(Graphics2D g, double x, double y, double tamanho) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.scale(tamanho / 64.0, tamanho / 64.0);

            g2.setColor(Tema.MARCA);
            g2.fill(new RoundRectangle2D.Double(0, 0, 64, 64, 30, 30));

            // Anel de progresso aberto no quadrante inferior direito.
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Arc2D.Double(12, 14.5, 30, 30, -25, 295, Arc2D.OPEN));

            // Cauda em degraus, saindo da abertura do anel.
            g2.setColor(Tema.XP);
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D degraus = new Path2D.Double();
            degraus.moveTo(33, 49.5);
            degraus.lineTo(40, 49.5);
            degraus.lineTo(40, 42.5);
            degraus.lineTo(46, 42.5);
            g2.draw(degraus);

            // Marcador de missão (losango) no topo da escada.
            Path2D losango = new Path2D.Double();
            losango.moveTo(51.5, 37.5);
            losango.lineTo(56.5, 42.5);
            losango.lineTo(51.5, 47.5);
            losango.lineTo(46.5, 42.5);
            losango.closePath();
            g2.fill(losango);
        } finally {
            g2.dispose();
        }
    }

    /** Ícone vetorial do símbolo, para rótulos e botões. */
    public static Icon simbolo(final int tamanho) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                pintarSimbolo((Graphics2D) g, x, y, tamanho);
            }

            @Override
            public int getIconWidth() {
                return tamanho;
            }

            @Override
            public int getIconHeight() {
                return tamanho;
            }
        };
    }

    /** Desenha o símbolo numa imagem com fundo transparente. */
    public static BufferedImage renderizar(int tamanho) {
        BufferedImage imagem = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagem.createGraphics();
        pintarSimbolo(g, 0, 0, tamanho);
        g.dispose();
        return imagem;
    }

    /**
     * Ícones da janela em vários tamanhos (o sistema escolhe o adequado para
     * barra de título, barra de tarefas e Alt+Tab). Usa os PNG do classpath e,
     * se algum faltar, desenha o símbolo.
     */
    public static List<Image> iconesJanela() {
        List<Image> icones = new ArrayList<>();
        for (int tamanho : TAMANHOS_ICONE) {
            Image imagem = lerPng("studyquest-icone-" + tamanho + ".png");
            icones.add(imagem != null ? imagem : renderizar(tamanho));
        }
        return icones;
    }

    /** Texto do logotipo em HTML simples: "Study" na cor do texto e "Quest" em destaque. */
    public static String logotipoHtml(boolean fundoEscuro, int tamanhoPx) {
        String corStudy = fundoEscuro ? "#E7EFED" : "#1D2228";
        String corQuest = fundoEscuro ? "#E8B54D" : "#0F5F5C";
        return "<html><span style='font-size:" + tamanhoPx + "px'><b><font color='" + corStudy + "'>Study</font>"
                + "<font color='" + corQuest + "'>Quest</font></b></span></html>";
    }

    private static Image lerPng(String nome) {
        try (InputStream entrada = Marca.class.getResourceAsStream(PASTA_RECURSOS + nome)) {
            return (entrada == null) ? null : ImageIO.read(entrada);
        } catch (IOException e) {
            return null;
        }
    }
}
