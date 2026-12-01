package studyquest.model;

import java.util.List;
import java.util.Map;

public final class Estatisticas {
    private Estatisticas() {}
    public static Map<Disciplina, Integer> tempoTotalFocoPorDisciplina(List<SessaoFoco> sessoes) {
        return Relatorio.tempoTotalFocoPorDisciplina(sessoes);
    }
    public static int tempoTotalFocoPorDisciplina(List<SessaoFoco> sessoes, Disciplina disciplina) {
        return Relatorio.tempoTotalFocoPorDisciplina(sessoes, disciplina);
    }
    public static int tempoTotalFoco(List<SessaoFoco> sessoes) {
        return Relatorio.tempoTotalFoco(sessoes);
    }
    public static int contarTarefasPorStatus(List<Tarefa> tarefas, Status status) {
        return Relatorio.contarTarefasPorStatus(tarefas, status);
    }
    public static int xpTotalTarefas(List<Tarefa> tarefas) {
        return Relatorio.xpTotalTarefas(tarefas);
    }
}