/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package studyquest.model;
import studyquest.model.*;
/**
 *
 * @author Ana Carolina LK
 */
import java.time.LocalDateTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class StudyQuestTest {

    private final LocalDateTime agora = LocalDateTime.of(2026, 10, 7, 10, 0);

    @Test
    public void deveLimparEvidenciaComNull() {
        Disciplina poo = new Disciplina("POO", "Giuvane", 60, 2);
        Tarefa tarefa = new Tarefa("Projeto", "Desc", poo, agora.plusDays(1), 3, Tarefa.CATEGORIA_ESTUDO);

        tarefa.setEvidencia("https://github.com/voidlabs/studyquest");
        assertTrue(tarefa.temEvidencia());

        // Ajuste do Módulo 6: null limpa a evidência
        tarefa.setEvidencia(null);
        assertFalse(tarefa.temEvidencia());
        assertNull(tarefa.getEvidencia());
    }

    @Test(expected = IllegalArgumentException.class)
    public void deveRejeitarEvidenciaEmBranco() {
        Disciplina poo = new Disciplina("POO", "Giuvane", 60, 2);
        Tarefa tarefa = new Tarefa("Projeto", "Desc", poo, agora.plusDays(1), 3, Tarefa.CATEGORIA_ESTUDO);

        // Passar só espaços deve lançar IllegalArgumentException
        tarefa.setEvidencia("   ");
    }

    @Test
    public void deveCriarSessaoFocoComDuracaoPadraoPomodoro() {
        Disciplina poo = new Disciplina("POO", "Giuvane", 60, 2);
        Tarefa tarefa = new Tarefa("Estudar", "Desc", poo, agora.plusDays(1), 2, Tarefa.CATEGORIA_ESTUDO);

        // Ajuste do Módulo 6: construtor sem minutos usa 25 min
        SessaoFoco sessao = new SessaoFoco(agora, tarefa);
        assertEquals(25, sessao.getDuracaoMinutos());
    }

    @Test
    public void deveReduzir15DeEnergiaAoConcluirEstudoComAtraso() {
        Usuario usuario = new Usuario("Ana");
        Disciplina poo = new Disciplina("POO", "Giuvane", 60, 2);
        Tarefa tarefaAtrasada = new Tarefa("Lista", "Desc", poo, agora.minusDays(1), 2, Tarefa.CATEGORIA_ESTUDO);

        tarefaAtrasada.concluir(agora);
        MotorGamificacao.aplicarConclusaoTarefa(usuario, tarefaAtrasada);

        // Ajuste do Módulo 6: energia inicial 100 - 15 = 85
        assertEquals(85, usuario.getEnergia());
        // XP de dificuldade 2 = 40; com atraso (50%) = 20
        assertEquals(20, usuario.getXpTotal());
    }

    @Test(expected = IllegalStateException.class)
    public void naoDevePermitirRecompensaDuplicada() {
        Usuario usuario = new Usuario("Ana");
        Disciplina poo = new Disciplina("POO", "Giuvane", 60, 2);
        Tarefa tarefa = new Tarefa("Entrega", "Desc", poo, agora.plusDays(1), 3, Tarefa.CATEGORIA_ESTUDO);

        tarefa.concluir(agora);
        MotorGamificacao.aplicarConclusaoTarefa(usuario, tarefa);

        // A segunda chamada deve lançar IllegalStateException
        MotorGamificacao.aplicarConclusaoTarefa(usuario, tarefa);
    }

    @Test
    public void deveSubirDeNivelAoAtingirLimiteDeXp() {
        Usuario usuario = new Usuario("Ana");
        boolean subiu = usuario.ganharXp(100);

        assertTrue(subiu);
        assertEquals(2, usuario.getNivel());
    }
}