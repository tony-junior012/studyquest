/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reúne relatórios e estatísticas do StudyQuest (ex.: tempo total de foco
 * por disciplina).
 */
public final class Relatorio {

    private Relatorio() {
        // Classe de utilitários: não deve ser instanciada.
    }

    /**
     * Soma a duração (em minutos) das sessões de foco agrupadas por disciplina.
     */
    public static Map<Disciplina, Integer> tempoTotalFocoPorDisciplina(List<SessaoFoco> sessoes) {
        Map<Disciplina, Integer> resultado = new HashMap<>();
        if (sessoes == null) {
            return resultado;
        }
        for (SessaoFoco sessao : sessoes) {
            if (sessao == null || sessao.getTarefa() == null) {
                continue;
            }
            Disciplina disciplina = sessao.getTarefa().getDisciplina();
            if (disciplina == null) {
                continue;
            }
            int atual = resultado.getOrDefault(disciplina, 0);
            resultado.put(disciplina, atual + sessao.getDuracaoMinutos());
        }
        return resultado;
    }

    /**
     * Tempo total de foco (em minutos) para uma disciplina específica.
     */
    public static int tempoTotalFocoPorDisciplina(List<SessaoFoco> sessoes, Disciplina disciplina) {
        if (sessoes == null || disciplina == null) {
            return 0;
        }
        int total = 0;
        for (SessaoFoco sessao : sessoes) {
            if (sessao == null || sessao.getTarefa() == null) {
                continue;
            }
            if (disciplina.equals(sessao.getTarefa().getDisciplina())) {
                total += sessao.getDuracaoMinutos();
            }
        }
        return total;
    }

    /**
     * Tempo total de foco (em minutos) de todas as sessões.
     */
    public static int tempoTotalFoco(List<SessaoFoco> sessoes) {
        int total = 0;
        if (sessoes == null) {
            return total;
        }
        for (SessaoFoco sessao : sessoes) {
            if (sessao != null) {
                total += sessao.getDuracaoMinutos();
            }
        }
        return total;
    }

    /**
     * Quantidade de tarefas em um determinado status.
     */
    public static int contarTarefasPorStatus(List<Tarefa> tarefas, Status status) {
        int total = 0;
        if (tarefas == null) {
            return total;
        }
        for (Tarefa t : tarefas) {
            if (t != null && t.getStatus() == status) {
                total++;
            }
        }
        return total;
    }

    /**
     * XP total que uma lista de tarefas concluídas vale.
     */
    public static int xpTotalTarefas(List<Tarefa> tarefas) {
        int total = 0;
        if (tarefas == null) {
            return total;
        }
        for (Tarefa t : tarefas) {
            if (t != null && t.estaConcluida()) {
                try {
                    total += MotorGamificacao.calcularXpTarefa(t);
                } catch (Exception ignored) {
                    // Ignora tarefas não aptas.
                }
            }
        }
        return total;
    }

    /**
     * Lista auxiliar para coletar sessões em uma lista mutável.
     */
    public static List<SessaoFoco> novaListaSessoes() {
        return new ArrayList<>();
    }
}