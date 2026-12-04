package studyquest.model;

import java.time.LocalDateTime;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Regras adicionadas para a persistência: identificadores e reconstrução de
 * objetos gravados sem perder o controle de recompensa. Não usa banco.
 */
public class RestauracaoPersistenciaTest {

    private final LocalDateTime agora = LocalDateTime.of(2026, 10, 7, 10, 0);
    private final Disciplina poo = new Disciplina("POO", "Giuvane", 60, 2);

    @Test
    public void tarefaRestauradaComRecompensaNaoGeraRecompensaDeNovo() {
        Tarefa tarefa = Tarefa.restaurar(7, "Projeto", "Desc", poo, agora.plusDays(1), agora,
                Dificuldade.TRES, Categoria.ESTUDO, Status.CONCLUIDA, null, true);
        assertEquals(Integer.valueOf(7), tarefa.getId());
        assertTrue(tarefa.estaConcluida());
        assertTrue(tarefa.recompensaFoiAplicada());
        try {
            MotorGamificacao.aplicarConclusaoTarefa(new Usuario("Ana"), tarefa);
            fail("Recompensa repetida deveria ser recusada.");
        } catch (IllegalStateException esperado) {
            // ok
        }
    }

    @Test
    public void tarefaRestauradaMantemStatusEEvidencia() {
        Tarefa tarefa = Tarefa.restaurar(3, "Lista", "", poo, agora.minusDays(1), null,
                Dificuldade.DOIS, Categoria.ESTUDO, Status.ATRASADA, "https://exemplo.com", false);
        assertEquals(Status.ATRASADA, tarefa.getStatus());
        assertEquals("https://exemplo.com", tarefa.getEvidenciaTexto());
        assertNull(tarefa.getDataConclusao());
    }

    @Test(expected = IllegalArgumentException.class)
    public void tarefaConcluidaExigeDataDeConclusao() {
        Tarefa.restaurar(1, "T", "", poo, agora, null, Dificuldade.UM, Categoria.ESTUDO, Status.CONCLUIDA, null, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void tarefaPendenteNaoPodeTerDataDeConclusao() {
        Tarefa.restaurar(1, "T", "", poo, agora, agora, Dificuldade.UM, Categoria.ESTUDO, Status.PENDENTE, null, false);
    }

    @Test(expected = IllegalStateException.class)
    public void recompensaSoEmTarefaConcluida() {
        Tarefa.restaurar(1, "T", "", poo, agora, null, Dificuldade.UM, Categoria.ESTUDO, Status.PENDENTE, null, true);
    }

    @Test(expected = IllegalStateException.class)
    public void sessaoRestauradaComRecompensaNaoGeraXpDeNovo() {
        Tarefa tarefa = new Tarefa("Estudar", "", poo, agora.plusDays(1), 2, Categoria.ESTUDO);
        SessaoFoco sessao = SessaoFoco.restaurar(5, agora, 25, tarefa, true);
        MotorGamificacao.aplicarSessaoFoco(new Usuario("Ana"), sessao);
    }

    @Test(expected = IllegalStateException.class)
    public void idNaoPodeSerTrocado() {
        Usuario usuario = new Usuario("Ana");
        usuario.setId(1);
        usuario.setId(2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void idDeveSerPositivo() {
        poo.setId(0);
    }

    @Test
    public void disciplinasComMesmoIdSaoIguais() {
        Disciplina a = new Disciplina("POO", "Giuvane", 60, 2);
        Disciplina b = new Disciplina("POO", "Giuvane", 60, 2);
        assertNotEquals(a, b); // sem id: objetos diferentes
        a.setId(10);
        b.setId(10);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
