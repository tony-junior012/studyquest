/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package studyquest.controller;

/**
 *
 * @author Intel
 */

/**
 * DTO que transporta o resumo das recompensas aplicadas após uma ação do usuário.
 */
public class ResultadoRecompensa {
    private final int xpGanho;
    private final int variacaoEnergia;
    private final int energiaAtual;
    private final int nivelAtual;
    private final boolean subiuNivel;

    /**
     * Construtor completo com os resultados calculados pelo MotorGamificacao.
     * @param xpGanho Quantidade de XP recebida na ação.
     * @param variacaoEnergia Saldo de energia ganho ou perdido.
     * @param energiaAtual Total de energia após a ação.
     * @param nivelAtual Nível atual do estudante após a ação.
     * @param subiuNivel Indica se houve evolução de nível nesta ação.
     */
    public ResultadoRecompensa(int xpGanho, int variacaoEnergia, int energiaAtual, int nivelAtual, boolean subiuNivel) {
        this.xpGanho = xpGanho;
        this.variacaoEnergia = variacaoEnergia;
        this.energiaAtual = energiaAtual;
        this.nivelAtual = nivelAtual;
        this.subiuNivel = subiuNivel;
    }

    /** @return Quantidade de XP recebida. */
    public int getXpGanho() {
        return xpGanho;
    }

    /** @return Variação de energia ocorrida. */
    public int getVariacaoEnergia() {
        return variacaoEnergia;
    }

    /** @return Energia total resultante. */
    public int getEnergiaAtual() {
        return energiaAtual;
    }

    /** @return Nível atual do estudante. */
    public int getNivelAtual() {
        return nivelAtual;
    }

    /** @return true se o estudante subiu de nível, false caso contrário. */
    public boolean isSubiuNivel() {
        return subiuNivel;
    }
}
