package studyquest.view;

import java.time.LocalDateTime;
import org.junit.Test;
import static org.junit.Assert.*;

/** Testa a contagem do Modo Foco com um relógio controlado (sem esperar de verdade). */
public class CronometroPomodoroTest {

    private static final long SEGUNDO = 1_000_000_000L;
    private static final LocalDateTime INICIO = LocalDateTime.of(2026, 12, 4, 14, 0);

    private long agoraNanos;
    private final CronometroPomodoro cronometro = new CronometroPomodoro(() -> agoraNanos, () -> INICIO);

    @Test
    public void contaORestanteERegistraOInicio() {
        cronometro.iniciar(25);
        assertEquals(CronometroPomodoro.Estado.RODANDO, cronometro.getEstado());
        assertEquals(INICIO, cronometro.getInicio());
        assertEquals(25 * 60_000L, cronometro.getRestanteMilis());

        agoraNanos += 90 * SEGUNDO;
        assertEquals(90_000L, cronometro.getDecorridoMilis());
        assertEquals(1, cronometro.getMinutosCompletos());
        assertEquals("23:30", CronometroPomodoro.formatar(cronometro.getRestanteMilis()));
        assertFalse(cronometro.terminou());
    }

    @Test
    public void pausasNaoContamComoFoco() {
        cronometro.iniciar(10);
        agoraNanos += 120 * SEGUNDO;
        cronometro.pausar();
        agoraNanos += 600 * SEGUNDO; // 10 minutos pausado
        assertEquals(120_000L, cronometro.getDecorridoMilis());
        cronometro.retomar();
        agoraNanos += 60 * SEGUNDO;
        assertEquals(3, cronometro.getMinutosCompletos());
        assertFalse(cronometro.terminou());
    }

    @Test
    public void terminaNaDuracaoPlanejadaSemPassarDoLimite() {
        cronometro.iniciar(1);
        agoraNanos += 75 * SEGUNDO;
        assertTrue(cronometro.terminou());
        assertEquals(0L, cronometro.getRestanteMilis());
        assertEquals(1, cronometro.getMinutosCompletos());
        assertEquals(1.0, cronometro.getProgresso(), 0.0001);
    }

    @Test
    public void pararDescartaASessao() {
        cronometro.iniciar(25);
        agoraNanos += 30 * SEGUNDO;
        cronometro.parar();
        assertFalse(cronometro.emAndamento());
        assertNull(cronometro.getInicio());
        assertEquals(0L, cronometro.getRestanteMilis());
        cronometro.iniciar(5); // pode começar outra
        assertTrue(cronometro.emAndamento());
    }

    @Test
    public void rejeitaTransicoesInvalidas() {
        try {
            cronometro.pausar();
            fail("Não deveria pausar sem iniciar.");
        } catch (IllegalStateException esperado) {
            // ok
        }
        try {
            cronometro.iniciar(0);
            fail("Duração zero deveria ser rejeitada.");
        } catch (IllegalArgumentException esperado) {
            // ok
        }
        cronometro.iniciar(5);
        try {
            cronometro.iniciar(5);
            fail("Não deveria iniciar duas vezes.");
        } catch (IllegalStateException esperado) {
            // ok
        }
        try {
            cronometro.retomar();
            fail("Não deveria retomar sem pausar.");
        } catch (IllegalStateException esperado) {
            // ok
        }
    }

    @Test
    public void formataHorasQuandoPassaDe60Minutos() {
        assertEquals("1:40:00", CronometroPomodoro.formatar(100 * 60_000L));
        assertEquals("00:01", CronometroPomodoro.formatar(1));
        assertEquals("00:00", CronometroPomodoro.formatar(0));
    }

    @Test
    public void prazoDigitadoNoFormularioEValidadoEstritamente() {
        assertEquals(LocalDateTime.of(2026, 12, 15, 23, 59), DialogoTarefa.lerPrazo(" 15/12/2026 23:59 "));
        assertNull(DialogoTarefa.lerPrazo("31/02/2026 10:00"));
        assertNull(DialogoTarefa.lerPrazo("2026-12-15 23:59"));
        assertNull(DialogoTarefa.lerPrazo(""));
    }
}
