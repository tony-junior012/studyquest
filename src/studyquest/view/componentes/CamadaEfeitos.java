package studyquest.view.componentes;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.Timer;
import studyquest.view.Tema;

/**
 * Camada transparente sobre a janela (glass pane) para efeitos de
 * celebração: o XP "voando" até a barra, confete e o anúncio de novo nível.
 *
 * <p>Só desenha. Os efeitos são disparados depois que o banco confirmou a
 * recompensa, e os valores mostrados vêm do resultado já gravado. Sem
 * animações (Reduzir animações), os voos e o confete são pulados e o
 * anúncio de nível aparece parado.</p>
 */
public class CamadaEfeitos extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int VOO_MS = 780;
    private static final int CONFETE_MS = 1500;
    private static final int ANUNCIO_MS = 3600;
    private static final Color[] CORES_CONFETE = {
        Tema.MARCA, Tema.XP, Tema.ENERGIA_ALTA, new Color(0xE8B54D), new Color(0x5FB3A9), new Color(0xD9694F)};

    private final List<Voo> voos = new ArrayList<>();
    private final List<Particula> particulas = new ArrayList<>();
    private final Timer quadro = new Timer(15, e -> avancar());
    private final Random sorteio = new Random();
    private Anuncio anuncio;
    private final MouseAdapter fecharAoClicar = new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) {
            fecharAnuncio();
        }
    };
    private final KeyEventDispatcher fecharPeloTeclado = e -> {
        if (anuncio != null && e.getID() == KeyEvent.KEY_PRESSED
                && (e.getKeyCode() == KeyEvent.VK_ESCAPE || e.getKeyCode() == KeyEvent.VK_ENTER
                || e.getKeyCode() == KeyEvent.VK_SPACE)) {
            fecharAnuncio();
            return true;
        }
        return false;
    };

    public CamadaEfeitos() {
        setOpaque(false);
        setVisible(false);
    }

    /**
     * Uma pílula com o texto sai de {@code origem}, faz um arco e chega em
     * {@code destino} (coordenadas desta camada); ao chegar chama
     * {@code aoChegar}. Sem animações, chama {@code aoChegar} na hora.
     */
    public void voar(String texto, Color cor, Point origem, Point destino, int atrasoMs, Runnable aoChegar) {
        if (!Movimento.ativo() || origem == null || destino == null) {
            if (aoChegar != null) {
                aoChegar.run();
            }
            return;
        }
        voos.add(new Voo(texto, cor, origem, destino, System.nanoTime() + atrasoMs * 1_000_000L, aoChegar));
        ligar();
    }

    /** Explosão de confete a partir do ponto (coordenadas desta camada). */
    public void confete(Point centro, int quantidade) {
        if (!Movimento.ativo() || centro == null) {
            return;
        }
        long agora = System.nanoTime();
        for (int i = 0; i < quantidade; i++) {
            double angulo = Math.toRadians(-90 + (sorteio.nextDouble() - 0.5) * 150);
            double velocidade = 260 + sorteio.nextDouble() * 380;
            particulas.add(new Particula(centro.x, centro.y,
                    Math.cos(angulo) * velocidade, Math.sin(angulo) * velocidade,
                    CORES_CONFETE[sorteio.nextInt(CORES_CONFETE.length)], sorteio.nextBoolean(),
                    sorteio.nextDouble() * Math.PI, (sorteio.nextDouble() - 0.5) * 14, agora));
        }
        ligar();
    }

    /**
     * Anuncia o novo nível no centro da janela, com confete. Fecha sozinho
     * depois de alguns segundos, com um clique ou com Esc/Enter/Espaço.
     */
    public void anunciarNivel(int nivel, String detalhe) {
        fecharAnuncio();
        anuncio = new Anuncio(nivel, detalhe, System.nanoTime());
        addMouseListener(fecharAoClicar); // enquanto o anúncio está aberto, o clique só o fecha
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(fecharPeloTeclado);
        if (getWidth() > 0) {
            confete(new Point(getWidth() / 2, getHeight() / 2 - 40), 70);
        }
        ligar();
    }

    /** Há um anúncio de nível aberto? */
    public boolean anunciando() {
        return anuncio != null;
    }

    /** Há algum efeito em andamento? */
    public boolean ativa() {
        return !voos.isEmpty() || !particulas.isEmpty() || anuncio != null;
    }

    public void fecharAnuncio() {
        if (anuncio == null) {
            return;
        }
        anuncio = null;
        removeMouseListener(fecharAoClicar);
        KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(fecharPeloTeclado);
        repaint();
        desligarSeOcioso();
    }

    private void ligar() {
        setVisible(true);
        if (!quadro.isRunning()) {
            quadro.start();
        }
        repaint();
    }

    private void desligarSeOcioso() {
        if (!ativa()) {
            quadro.stop();
            setVisible(false);
        }
    }

    private void avancar() {
        long agora = System.nanoTime();
        for (Iterator<Voo> it = voos.iterator(); it.hasNext();) {
            Voo v = it.next();
            if (v.progresso(agora) >= 1) {
                it.remove();
                if (v.aoChegar != null) {
                    v.aoChegar.run();
                }
            }
        }
        particulas.removeIf(p -> (agora - p.inicio) / 1e6 > CONFETE_MS);
        if (anuncio != null && (agora - anuncio.inicio) / 1e6 > ANUNCIO_MS) {
            fecharAnuncio();
        }
        repaint();
        desligarSeOcioso();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        long agora = System.nanoTime();
        if (anuncio != null) {
            pintarVeu(g2, agora);
        }
        for (Particula p : particulas) {
            p.pintar(g2, agora);
        }
        if (anuncio != null) {
            // O cartão fica à frente do confete para o texto continuar legível.
            pintarAnuncio(g2, agora);
        }
        for (Voo v : voos) {
            v.pintar(g2, agora);
        }
        g2.dispose();
    }

    private float alfaAnuncio(double ms) {
        double entrada = Movimento.ativo() ? Math.min(1, ms / 380) : 1;
        double saida = Movimento.ativo() ? Math.max(0, Math.min(1, (ANUNCIO_MS - ms) / 300)) : 1;
        return (float) Math.min(entrada, saida);
    }

    /** Véu escuro atrás do anúncio de nível. */
    private void pintarVeu(Graphics2D g, long agora) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.SrcOver.derive(alfaAnuncio((agora - anuncio.inicio) / 1e6) * 0.32f));
        g2.setColor(Tema.LATERAL);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }

    private void pintarAnuncio(Graphics2D g, long agora) {
        double ms = (agora - anuncio.inicio) / 1e6;
        double entrada = Movimento.ativo() ? Math.min(1, ms / 380) : 1;
        float alfa = alfaAnuncio(ms);
        Graphics2D g2 = (Graphics2D) g.create();

        double escala = Movimento.ativo() ? 0.86 + 0.14 * Movimento.elastico(entrada) : 1;
        int w = 380;
        int h = 210;
        int cx = getWidth() / 2;
        int cy = getHeight() / 2 - 20;
        g2.setComposite(AlphaComposite.SrcOver.derive(alfa));
        AffineTransform base = g2.getTransform();
        g2.translate(cx, cy);
        g2.scale(escala, escala);
        g2.translate(-w / 2.0, -h / 2.0);
        g2.setColor(Tema.SUPERFICIE);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 22, 22));
        g2.setColor(Tema.XP);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 22, 22));

        // Medalha: círculo âmbar com o número do nível e raios girando devagar.
        int mx = w / 2;
        int my = 62;
        double giro = Movimento.ativo() ? ms / 1000.0 * 0.8 : 0;
        g2.setColor(Tema.XP_SUAVE);
        for (int i = 0; i < 12; i++) {
            double a = giro + i * Math.PI / 6;
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int) (mx + Math.cos(a) * 34), (int) (my + Math.sin(a) * 34),
                    (int) (mx + Math.cos(a) * 44), (int) (my + Math.sin(a) * 44));
        }
        g2.setColor(Tema.XP);
        g2.fillOval(mx - 28, my - 28, 56, 56);
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.fonte(Font.BOLD, 24f));
        centralizar(g2, String.valueOf(anuncio.nivel), mx, my + 9);

        g2.setColor(Tema.TEXTO);
        g2.setFont(Tema.fonte(Font.BOLD, 22f));
        centralizar(g2, "Nível " + anuncio.nivel + "!", mx, 128);
        g2.setColor(Tema.TEXTO_SECUNDARIO);
        g2.setFont(Tema.corpo());
        centralizar(g2, anuncio.detalhe, mx, 156);
        g2.setFont(Tema.pequena());
        centralizar(g2, "Clique ou pressione Enter para continuar", mx, 186);
        g2.setTransform(base);
        g2.dispose();
    }

    private static void centralizar(Graphics2D g2, String texto, int cx, int base) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, cx - fm.stringWidth(texto) / 2, base);
    }

    /** Pílula em voo do ponto de origem até a barra de destino. */
    private static final class Voo {
        final String texto;
        final Color cor;
        final Point de;
        final Point para;
        final long inicio;
        final Runnable aoChegar;

        Voo(String texto, Color cor, Point de, Point para, long inicio, Runnable aoChegar) {
            this.texto = texto;
            this.cor = cor;
            this.de = de;
            this.para = para;
            this.inicio = inicio;
            this.aoChegar = aoChegar;
        }

        double progresso(long agora) {
            return Math.max(0, (agora - inicio) / 1e6 / VOO_MS);
        }

        void pintar(Graphics2D g, long agora) {
            double bruto = progresso(agora);
            if (agora < inicio) {
                return;
            }
            double t = Movimento.suaveNasPontas(Math.min(1, bruto));
            // Curva quadrática com o ponto de controle acima da linha reta: o chip "sobe" antes de descer.
            double cx = (de.x + para.x) / 2.0;
            double cy = Math.min(de.y, para.y) - 120;
            double x = (1 - t) * (1 - t) * de.x + 2 * (1 - t) * t * cx + t * t * para.x;
            double y = (1 - t) * (1 - t) * de.y + 2 * (1 - t) * t * cy + t * t * para.y;
            double surgir = Math.min(1, bruto / 0.15);
            double escala = (0.6 + 0.4 * Movimento.elastico(surgir)) * (1 - 0.35 * t);
            float alfa = (float) (bruto > 0.85 ? Math.max(0, (1 - bruto) / 0.15) : 1);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.SrcOver.derive(alfa));
            g2.translate(x, y);
            g2.scale(escala, escala);
            g2.setFont(Tema.fonte(Font.BOLD, 15f));
            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(texto) + 26;
            int h = 30;
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fill(new RoundRectangle2D.Double(-w / 2.0, -h / 2.0 + 3, w, h, h, h));
            g2.setColor(cor);
            g2.fill(new RoundRectangle2D.Double(-w / 2.0, -h / 2.0, w, h, h, h));
            g2.setColor(Color.WHITE);
            g2.drawString(texto, -fm.stringWidth(texto) / 2, (fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Pedaço de confete: posição, velocidade, gravidade e giro. */
    private static final class Particula {
        final double x0;
        final double y0;
        final double vx;
        final double vy;
        final Color cor;
        final boolean redonda;
        final double angulo0;
        final double giro;
        final long inicio;

        Particula(double x0, double y0, double vx, double vy, Color cor, boolean redonda,
                  double angulo0, double giro, long inicio) {
            this.x0 = x0;
            this.y0 = y0;
            this.vx = vx;
            this.vy = vy;
            this.cor = cor;
            this.redonda = redonda;
            this.angulo0 = angulo0;
            this.giro = giro;
            this.inicio = inicio;
        }

        void pintar(Graphics2D g, long agora) {
            double s = (agora - inicio) / 1e9;
            double arrasto = Math.exp(-1.6 * s);
            double x = x0 + vx * (1 - arrasto) / 1.6;
            double y = y0 + vy * (1 - arrasto) / 1.6 + 420 * s * s;
            float alfa = (float) Math.max(0, Math.min(1, (CONFETE_MS / 1000.0 - s) / 0.45));
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.SrcOver.derive(alfa));
            g2.translate(x, y);
            g2.rotate(angulo0 + giro * s);
            g2.setColor(cor);
            if (redonda) {
                g2.fillOval(-3, -3, 7, 7);
            } else {
                g2.scale(1, Math.cos(s * 9 + angulo0)); // "vira" no ar
                g2.fillRect(-3, -5, 6, 10);
            }
            g2.dispose();
        }
    }

    /** Dados do anúncio de nível aberto. */
    private static final class Anuncio {
        final int nivel;
        final String detalhe;
        final long inicio;

        Anuncio(int nivel, String detalhe, long inicio) {
            this.nivel = nivel;
            this.detalhe = detalhe;
            this.inicio = inicio;
        }
    }
}
