package studyquest.view;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import org.junit.Test;
import studyquest.view.componentes.Calendario;
import studyquest.view.componentes.CampoData;
import studyquest.view.componentes.CampoDataHora;
import static org.junit.Assert.*;

/**
 * Seletores de data da interface: o valor é sempre LocalDate/LocalDateTime,
 * datas inexistentes são recusadas e o calendário navega corretamente.
 */
public class CamposDataTest {

    @Test
    public void campoDataInterpretaSoDatasReais() {
        assertEquals(LocalDate.of(2026, 12, 15), CampoData.interpretar(" 15/12/2026 "));
        assertEquals(LocalDate.of(2028, 2, 29), CampoData.interpretar("29/02/2028")); // ano bissexto
        assertNull(CampoData.interpretar("29/02/2027"));
        assertNull(CampoData.interpretar("31/02/2026"));
        assertNull(CampoData.interpretar("10/13/2026"));
        assertNull(CampoData.interpretar("2026-12-15"));
        assertNull(CampoData.interpretar(""));
        assertNull(CampoData.interpretar(null));
    }

    @Test
    public void campoDataGuardaEDevolveLocalDate() {
        CampoData campo = new CampoData("Teste");
        assertNull(campo.getData());
        campo.setData(LocalDate.of(2027, 1, 5));
        assertEquals("05/01/2027", campo.getCampoTexto().getText());
        assertEquals(LocalDate.of(2027, 1, 5), campo.getData());
        campo.getCampoTexto().setText("31/04/2027");
        assertNull(campo.getData());
        assertTrue(campo.temTextoInvalido());
        campo.getCampoTexto().setText("");
        assertFalse("Vazio não é 'inválido', é ausente", campo.temTextoInvalido());
    }

    @Test
    public void campoDataHoraCompoeDataEHorario() {
        CampoDataHora campo = new CampoDataHora("Prazo");
        LocalDateTime prazo = LocalDateTime.of(2026, 12, 20, 18, 30);
        campo.setDataHora(prazo);
        assertEquals(prazo, campo.getDataHora());
        campo.getCampoData().getCampoTexto().setText("31/02/2026");
        assertNull("Data inválida não vira prazo", campo.getDataHora());
    }

    @Test
    public void calendarioComecaNoDomingoECobreOMesInteiro() {
        // Dezembro de 2026 começa numa terça: a grade abre no domingo 29/11.
        LocalDate inicio = gradeDe(YearMonth.of(2026, 12));
        assertEquals(LocalDate.of(2026, 11, 29), inicio);
        assertEquals(DayOfWeek.SUNDAY, inicio.getDayOfWeek());
        // Mês que começa no domingo não mostra dias do mês anterior.
        assertEquals(LocalDate.of(2026, 11, 1), gradeDe(YearMonth.of(2026, 11)));
        // 6 semanas sempre alcançam o último dia do mês.
        for (int m = 1; m <= 12; m++) {
            YearMonth mes = YearMonth.of(2027, m);
            assertFalse(gradeDe(mes).plusDays(41).isBefore(mes.atEndOfMonth()));
        }
    }

    @Test
    public void calendarioNavegaPorMesEAnoEDevolveADataEscolhida() {
        final LocalDate[] escolhida = new LocalDate[1];
        Calendario c = new Calendario(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 1, 10), d -> escolhida[0] = d);
        assertEquals(YearMonth.of(2026, 1), c.getMes());
        c.moverCursor(c.getDiaEmDestaque().plusMonths(1)); // 31/01 + 1 mês = 28/02
        assertEquals(LocalDate.of(2026, 2, 28), c.getDiaEmDestaque());
        assertEquals(YearMonth.of(2026, 2), c.getMes());
        c.moverCursor(c.getDiaEmDestaque().plusYears(1));
        assertEquals(YearMonth.of(2027, 2), c.getMes());
        assertNull("Navegar não escolhe a data", escolhida[0]);
    }

    private static LocalDate gradeDe(YearMonth mes) {
        try {
            java.lang.reflect.Method m = Calendario.class.getDeclaredMethod("inicioDaGrade", YearMonth.class);
            m.setAccessible(true);
            return (LocalDate) m.invoke(null, mes);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
