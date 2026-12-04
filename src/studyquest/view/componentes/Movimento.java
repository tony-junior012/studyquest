package studyquest.view.componentes;

import java.awt.Color;
import java.util.function.DoubleConsumer;
import java.util.function.IntFunction;
import java.util.prefs.Preferences;
import javax.swing.JLabel;
import javax.swing.Timer;

/**
 * Animações curtas da interface (barras, transição de telas, avisos).
 *
 * <p>Toda animação roda no Timer do Swing, ou seja, na Event Dispatch Thread,
 * e só altera o que é desenhado: nunca valores do domínio. Com as animações
 * desligadas (preferência "Reduzir animações" no Perfil, ou
 * {@code -Dstudyquest.animacoes=false}) o estado final aparece direto.</p>
 */
public final class Movimento {

    /** Duração padrão das transições curtas (ms). */
    public static final int CURTA = 160;
    /** Duração das barras de XP e Energia (ms). */
    public static final int BARRA = 650;

    /** Duração da contagem de números (ms). */
    public static final int CONTAGEM = 700;

    private static final String CHAVE = "reduzirAnimacoes";
    private static final String CHAVE_NUMERO = "studyquest.numero";
    private static final String CHAVE_TIMER = "studyquest.contagem";
    private static final int QUADRO_MS = 15;
    private static Boolean reduzir;

    private Movimento() {
        // Classe utilitária: não deve ser instanciada.
    }

    /** As animações estão ligadas? */
    public static synchronized boolean ativo() {
        if (reduzir == null) {
            boolean porPropriedade = "false".equalsIgnoreCase(System.getProperty("studyquest.animacoes"));
            reduzir = porPropriedade || preferencias().getBoolean(CHAVE, false);
        }
        return !reduzir;
    }

    /** Liga/desliga as animações e guarda a escolha nas preferências do usuário do sistema. */
    public static synchronized void definirReducao(boolean reduzirAnimacoes) {
        reduzir = reduzirAnimacoes;
        try {
            preferencias().putBoolean(CHAVE, reduzirAnimacoes);
        } catch (RuntimeException e) {
            // Sem acesso às preferências: a escolha vale só nesta execução.
        }
    }

    /**
     * Anima de 0 a 1 com desaceleração suave (ease-out). Sem animação, chama
     * {@code passo.accept(1)} e {@code fim} imediatamente.
     *
     * @return o Timer em execução (para interromper), ou null se não animou
     */
    public static Timer animar(int duracaoMs, DoubleConsumer passo, Runnable fim) {
        if (!ativo() || duracaoMs <= 0) {
            passo.accept(1);
            if (fim != null) {
                fim.run();
            }
            return null;
        }
        final long inicio = System.nanoTime();
        final Timer timer = new Timer(QUADRO_MS, null);
        timer.addActionListener(e -> {
            double t = Math.min(1, (System.nanoTime() - inicio) / 1e6 / duracaoMs);
            passo.accept(suavizar(t));
            if (t >= 1) {
                timer.stop();
                if (fim != null) {
                    fim.run();
                }
            }
        });
        passo.accept(0);
        timer.start();
        return timer;
    }

    /** Anima depois de um atraso (para entradas escalonadas). */
    public static void animarDepois(int atrasoMs, final int duracaoMs, final DoubleConsumer passo, final Runnable fim) {
        if (!ativo() || atrasoMs <= 0) {
            animar(duracaoMs, passo, fim);
            return;
        }
        passo.accept(0);
        Timer espera = new Timer(atrasoMs, e -> animar(duracaoMs, passo, fim));
        espera.setRepeats(false);
        espera.start();
    }

    /**
     * Conta o número exibido no rótulo do valor anterior até o novo (ex.:
     * 40 → 100 XP). Na primeira vez, ou sem animações, mostra o valor direto.
     * Só apresentação: o valor final é exatamente o recebido.
     */
    public static void contar(final JLabel rotulo, final int ate, final IntFunction<String> formato) {
        Object anterior = rotulo.getClientProperty(CHAVE_NUMERO);
        Object animacao = rotulo.getClientProperty(CHAVE_TIMER);
        if (animacao instanceof Timer) {
            ((Timer) animacao).stop();
        }
        rotulo.putClientProperty(CHAVE_NUMERO, ate);
        if (!(anterior instanceof Integer) || (Integer) anterior == ate || !ativo() || !rotulo.isShowing()) {
            rotulo.setText(formato.apply(ate));
            return;
        }
        final int de = (Integer) anterior;
        Timer t = animar(CONTAGEM, f -> rotulo.setText(formato.apply((int) Math.round(de + (ate - de) * f))),
                () -> rotulo.setText(formato.apply(ate)));
        rotulo.putClientProperty(CHAVE_TIMER, t);
    }

    /** Mistura linear entre duas cores (t = 0 → a, t = 1 → b). */
    public static Color misturar(Color a, Color b, double t) {
        double f = Math.max(0, Math.min(1, t));
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * f),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * f),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * f),
                (int) Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * f));
    }

    /** Curva com leve ultrapassagem no fim (para elementos que "assentam" com elasticidade). */
    public static double elastico(double t) {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        double r = t - 1;
        return 1 + c3 * r * r * r + c1 * r * r;
    }

    /** Curva suave nas duas pontas (trajetórias). */
    public static double suaveNasPontas(double t) {
        return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }

    /** Curva ease-out cúbica: rápida no início, assenta no fim. */
    public static double suavizar(double t) {
        double r = 1 - t;
        return 1 - r * r * r;
    }

    private static Preferences preferencias() {
        return Preferences.userRoot().node("studyquest");
    }
}
