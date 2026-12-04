package studyquest.view;

import java.sql.SQLException;
import java.time.LocalDateTime;
import org.junit.Test;
import studyquest.controller.RegraNegocioException;
import studyquest.util.StudyQuestException;
import static org.junit.Assert.*;

/** Mensagens mostradas ao usuário: regras aparecem; detalhes internos, não. */
public class MensagensTest {

    private static final String GENERICA = "Ocorreu um erro inesperado. A operação não foi concluída; tente novamente.";

    @Test
    public void mensagensDeRegraEDeBancoSaoMostradas() {
        assertEquals("Título da tarefa não pode ser vazio.",
                Mensagens.de(new RegraNegocioException("Título da tarefa não pode ser vazio.")));
        assertEquals("Não foi possível conectar ao banco de dados.",
                Mensagens.de(new StudyQuestException("Não foi possível conectar ao banco de dados.",
                        new SQLException("Access denied for user 'root'@'localhost'"))));
    }

    @Test
    public void detalhesInternosNaoChegamAoUsuario() {
        String interno = Mensagens.de(new RegraNegocioException(
                "Erro inesperado ao processar a operação: Cannot invoke \"String.trim()\"", new NullPointerException()));
        assertEquals(GENERICA, interno);
        assertEquals(GENERICA, Mensagens.de(new NullPointerException("campo x")));
        assertEquals(GENERICA, Mensagens.de(new IllegalStateException((String) null)));
    }

    @Test
    public void prazoRelativoEMinutos() {
        LocalDateTime agora = LocalDateTime.of(2026, 12, 4, 12, 0);
        assertEquals("hoje, 23:59", Mensagens.prazoRelativo(agora.withHour(23).withMinute(59), agora));
        assertEquals("amanhã, 18:00", Mensagens.prazoRelativo(agora.plusDays(1).withHour(18), agora));
        assertEquals("atrasada há 2 dias", Mensagens.prazoRelativo(agora.minusDays(2), agora));
        assertEquals("1 h 40 min", Mensagens.minutos(100));
        assertEquals("25 min", Mensagens.minutos(25));
    }
}
