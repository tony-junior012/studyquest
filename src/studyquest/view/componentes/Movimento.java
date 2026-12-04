package studyquest.view.componentes;

import java.util.function.DoubleConsumer;
import java.util.prefs.Preferences;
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

    private static final String CHAVE = "reduzirAnimacoes";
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

    /** Curva ease-out cúbica: rápida no início, assenta no fim. */
    static double suavizar(double t) {
        double r = 1 - t;
        return 1 - r * r * r;
    }

    private static Preferences preferencias() {
        return Preferences.userRoot().node("studyquest");
    }
}
