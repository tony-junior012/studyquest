package studyquest.view;

import java.time.LocalDateTime;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Contagem regressiva do Modo Foco, sem dependência de Swing: a tela só
 * consulta o estado a cada tique. O relógio é injetável para os testes.
 *
 * <p>O tempo decorrido exclui as pausas. O início registrado da sessão é o
 * momento do primeiro "Iniciar".</p>
 */
public class CronometroPomodoro {

    /** Situação da contagem. */
    public enum Estado { PARADO, RODANDO, PAUSADO }

    private static final long NANOS_POR_MILI = 1_000_000L;
    private static final long MILIS_POR_MINUTO = 60_000L;

    private final LongSupplier relogioNanos;
    private final Supplier<LocalDateTime> agora;

    private Estado estado = Estado.PARADO;
    private long duracaoMilis;
    private long acumuladoNanos;
    private long retomadoEm;
    private LocalDateTime inicio;

    /** Usa o relógio do sistema. */
    public CronometroPomodoro() {
        this(System::nanoTime, LocalDateTime::now);
    }

    public CronometroPomodoro(LongSupplier relogioNanos, Supplier<LocalDateTime> agora) {
        this.relogioNanos = relogioNanos;
        this.agora = agora;
    }

    /**
     * Começa uma nova contagem.
     *
     * @param minutos duração planejada (maior que zero)
     */
    public void iniciar(int minutos) {
        if (minutos <= 0) {
            throw new IllegalArgumentException("A duração deve ser maior que zero.");
        }
        if (estado != Estado.PARADO) {
            throw new IllegalStateException("Já existe uma sessão em andamento.");
        }
        duracaoMilis = minutos * MILIS_POR_MINUTO;
        acumuladoNanos = 0;
        inicio = agora.get();
        retomadoEm = relogioNanos.getAsLong();
        estado = Estado.RODANDO;
    }

    public void pausar() {
        if (estado != Estado.RODANDO) {
            throw new IllegalStateException("A sessão não está rodando.");
        }
        acumuladoNanos += relogioNanos.getAsLong() - retomadoEm;
        estado = Estado.PAUSADO;
    }

    public void retomar() {
        if (estado != Estado.PAUSADO) {
            throw new IllegalStateException("A sessão não está pausada.");
        }
        retomadoEm = relogioNanos.getAsLong();
        estado = Estado.RODANDO;
    }

    /** Volta ao estado parado, sem registrar nada. */
    public void parar() {
        estado = Estado.PARADO;
        acumuladoNanos = 0;
        inicio = null;
    }

    /** Tempo focado até agora, sem contar pausas, limitado à duração planejada. */
    public long getDecorridoMilis() {
        long nanos = acumuladoNanos;
        if (estado == Estado.RODANDO) {
            nanos += relogioNanos.getAsLong() - retomadoEm;
        }
        return Math.min(nanos / NANOS_POR_MILI, duracaoMilis);
    }

    public long getRestanteMilis() {
        return estado == Estado.PARADO ? 0 : duracaoMilis - getDecorridoMilis();
    }

    /** Minutos completos focados (o que pode ser registrado). */
    public int getMinutosCompletos() {
        return (int) (getDecorridoMilis() / MILIS_POR_MINUTO);
    }

    public int getMinutosPlanejados() {
        return (int) (duracaoMilis / MILIS_POR_MINUTO);
    }

    /** Fração concluída, de 0 a 1. */
    public double getProgresso() {
        return duracaoMilis == 0 ? 0 : (double) getDecorridoMilis() / duracaoMilis;
    }

    /** true quando a contagem chegou a zero. */
    public boolean terminou() {
        return estado != Estado.PARADO && getDecorridoMilis() >= duracaoMilis;
    }

    public boolean emAndamento() {
        return estado != Estado.PARADO;
    }

    public Estado getEstado() {
        return estado;
    }

    /** Momento do primeiro "Iniciar" (data/hora de início da sessão). */
    public LocalDateTime getInicio() {
        return inicio;
    }

    /** Tempo restante no formato mm:ss (ou h:mm:ss). */
    public static String formatar(long milis) {
        long totalSegundos = (milis + 999) / 1000;
        long horas = totalSegundos / 3600;
        long minutos = (totalSegundos % 3600) / 60;
        long segundos = totalSegundos % 60;
        if (horas > 0) {
            return String.format("%d:%02d:%02d", horas, minutos, segundos);
        }
        return String.format("%02d:%02d", minutos, segundos);
    }
}
