package studyquest.controller;

import studyquest.model.Usuario;

/**
 * DTO que encapsula os dados consolidados do progresso do usuário para exibição na interface.
 *
 * @author Nicolli
 */
public class ProgressoUsuario {
    private final int usuarioId;
    private final String nome;
    private final int nivel;
    private final int xpTotal;
    private final int limiteXpProximoNivel;
    private final int xpInicioNivel;
    private final int energiaAtual;

    /**
     * Construtor que extrai os dados atuais do modelo Usuario.
     * @param usuarioId Identificador do usuário.
     * @param usuario Objeto Usuario com os dados atualizados.
     * @throws IllegalArgumentException se o usuário for nulo.
     */
    public ProgressoUsuario(int usuarioId, Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário é obrigatório.");
        }
        this.usuarioId = usuarioId;
        this.nome = usuario.getNome();
        this.nivel = usuario.getNivel();
        this.xpTotal = usuario.getXpTotal();
        this.limiteXpProximoNivel = usuario.getLimiteXpProximoNivel();
        this.xpInicioNivel = usuario.getXpInicioNivelAtual();
        this.energiaAtual = usuario.getEnergia();
    }

    /** @return ID do usuário. */
    public int getUsuarioId() {
        return usuarioId;
    }

    /** @return Nome do usuário. */
    public String getNome() {
        return nome;
    }

    /** @return Nível atual do usuário. */
    public int getNivel() {
        return nivel;
    }

    /** @return Quantidade atual de XP acumulada. */
    public int getXpTotal() {
        return xpTotal;
    }
    
    /** @return XP total necessário para alcançar o próximo nível. */
    public int getLimiteXpProximoNivel(){
       return limiteXpProximoNivel; 
    }
    
    /** @return XP acumulado em que o nível atual começou. */
    public int getXpInicioNivel() {
        return xpInicioNivel;
    }

    /** @return XP que ainda falta para o próximo nível. */
    public int getXpFaltante() {
        return limiteXpProximoNivel - xpTotal;
    }

    /** @return Quantidade atual de energia do usuário. */
    public int getEnergiaAtual() {
        return energiaAtual;
    }
}
