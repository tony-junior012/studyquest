/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

/**
 * Reúne as regras de pontuação do StudyQuest (XP e Energia).
 */
public final class MotorGamificacao {

    /** XP de uma tarefa de Estudo no prazo = dificuldade x este valor. */
    public static final int XP_POR_PONTO_DIFICULDADE = 20;

    /** Percentual do XP mantido quando a tarefa de Estudo é concluída com atraso. */
    public static final int PERCENTUAL_XP_ATRASO = 50;

    /** Energia recuperada ao concluir um Estudo no prazo. */
    public static final int ENERGIA_ESTUDO_NO_PRAZO = 5;

    /** Energia perdida ao concluir um Estudo com atraso (-15 pontos). */
    public static final int ENERGIA_ESTUDO_ATRASADO = 15;

    /** Energia recuperada ao concluir uma tarefa de Lazer. */
    public static final int ENERGIA_LAZER = 10;

    /** XP concedido por minuto de sessão de foco. */
    public static final int XP_POR_MINUTO_FOCO = 1;

    private static final int PERCENTUAL_TOTAL = 100;

    private MotorGamificacao() {
        // Classe de regras: não deve ser instanciada.
    }

    /**
     * Calcula o XP de uma tarefa concluída, sem alterar nenhum objeto.
     * Estudo no prazo: dificuldade x XP_POR_PONTO_DIFICULDADE; com atraso:
     * PERCENTUAL_XP_ATRASO% desse valor; Lazer: 0.
     *
     * @param tarefa tarefa já concluída
     * @return XP que a tarefa vale
     * @throws IllegalArgumentException se a tarefa for nula
     * @throws IllegalStateException    se a tarefa ainda não foi concluída
     */
    public static int calcularXpTarefa(Tarefa tarefa) {
        Validacao.exigirNaoNulo(tarefa, "Tarefa");
        exigirTarefaConcluida(tarefa);

        if (tarefa.getCategoria() == Categoria.LAZER) {
            return 0;
        }
        int xpBase = tarefa.getDificuldade().getValor() * XP_POR_PONTO_DIFICULDADE;
        if (tarefa.foiConcluidaNoPrazo()) {
            return xpBase;
        }
        return xpBase * PERCENTUAL_XP_ATRASO / PERCENTUAL_TOTAL;
    }

    /**
     * Concede ao usuário a recompensa pela conclusão da tarefa (XP e Energia)
     * e marca a tarefa para que a recompensa não seja pega duas vezes.
     * Energia: Estudo no prazo recupera ENERGIA_ESTUDO_NO_PRAZO; com atraso perde
     * ENERGIA_ESTUDO_ATRASADO; Lazer recupera ENERGIA_LAZER.
     *
     * @param usuario usuário que recebe a recompensa
     * @param tarefa  tarefa já concluída
     * @return true se o usuário subiu de nível com esta recompensa
     * @throws IllegalArgumentException se usuário ou tarefa forem nulos
     * @throws IllegalStateException    se a tarefa não está concluída ou já foi recompensada
     */
    public static boolean aplicarConclusaoTarefa(Usuario usuario, Tarefa tarefa) {
        Validacao.exigirNaoNulo(usuario, "Usuário");
        Validacao.exigirNaoNulo(tarefa, "Tarefa");
        exigirTarefaConcluida(tarefa);
        if (tarefa.isRecompensaAplicada()) {
            throw new IllegalStateException("A recompensa desta tarefa já foi aplicada.");
        }

        boolean subiuDeNivel = usuario.ganharXp(calcularXpTarefa(tarefa));
        aplicarEnergiaTarefa(usuario, tarefa);
        tarefa.marcarRecompensaAplicada();
        return subiuDeNivel;
    }

    /**
     * Calcula o XP de uma sessão de foco: XP_POR_MINUTO_FOCO por minuto.
     *
     * @param sessao sessão realizada
     * @return XP que a sessão vale
     * @throws IllegalArgumentException se a sessão for nula
     */
    public static int calcularXpFoco(SessaoFoco sessao) {
        Validacao.exigirNaoNulo(sessao, "Sessão de foco");
        return sessao.getDuracaoMinutos() * XP_POR_MINUTO_FOCO;
    }

    /**
     * Converte a sessão de foco em XP para o usuário e marca a sessão como
     * recompensada. A sessão não altera a Energia.
     *
     * @param usuario usuário que recebe o XP
     * @param sessao  sessão realizada
     * @return true se o usuário subiu de nível com este XP
     * @throws IllegalArgumentException se usuário ou sessão forem nulos
     * @throws IllegalStateException    se a sessão já foi recompensada
     */
    public static boolean aplicarSessaoFoco(Usuario usuario, SessaoFoco sessao) {
        Validacao.exigirNaoNulo(usuario, "Usuário");
        Validacao.exigirNaoNulo(sessao, "Sessão de foco");
        if (sessao.isRecompensaAplicada()) {
            throw new IllegalStateException("A recompensa desta sessão já foi aplicada.");
        }

        boolean subiuDeNivel = usuario.ganharXp(calcularXpFoco(sessao));
        sessao.marcarRecompensaAplicada();
        return subiuDeNivel;
    }

    /** Ajusta a Energia conforme categoria e pontualidade da tarefa. */
    private static void aplicarEnergiaTarefa(Usuario usuario, Tarefa tarefa) {
        if (tarefa.getCategoria() == Categoria.LAZER) {
            usuario.recuperarEnergia(ENERGIA_LAZER);
        } else if (tarefa.foiConcluidaNoPrazo()) {
            usuario.recuperarEnergia(ENERGIA_ESTUDO_NO_PRAZO);
        } else {
            usuario.reduzirEnergia(ENERGIA_ESTUDO_ATRASADO);
        }
    }

    /** Tempo total de foco (em minutos) agrupado por disciplina. */
    public static java.util.Map<Disciplina, Integer> tempoTotalFocoPorDisciplina(java.util.List<SessaoFoco> sessoes) {
        return Relatorio.tempoTotalFocoPorDisciplina(sessoes);
    }

    /** Tempo total de foco (em minutos) para uma disciplina específica. */
    public static int tempoTotalFocoPorDisciplina(java.util.List<SessaoFoco> sessoes, Disciplina disciplina) {
        return Relatorio.tempoTotalFocoPorDisciplina(sessoes, disciplina);
    }

    /** Tempo total de foco (em minutos) de todas as sessões. */
    public static int tempoTotalFoco(java.util.List<SessaoFoco> sessoes) {
        return Relatorio.tempoTotalFoco(sessoes);
    }

    /** Impede calcular ou aplicar recompensa de tarefa que ainda não foi concluída. */
    private static void exigirTarefaConcluida(Tarefa tarefa) {
        if (!tarefa.estaConcluida()) {
            throw new IllegalStateException("A tarefa precisa estar concluída para gerar recompensa.");
        }
    }
}