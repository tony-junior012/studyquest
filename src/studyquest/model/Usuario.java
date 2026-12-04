/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

/**
 * Representa o perfil gamificado do estudante no StudyQuest, ele guarda o progresso (XP e nível)e o bem-estar 
 * (Energia). É responsável por aplicar a regra de subida de nível e manter a Energia entre 0 e 100.
 */
public class Usuario {
    
    public static final int ENERGIA_MINIMA = 0;
    public static final int ENERGIA_MAXIMA = 100;
    public static final int ENERGIA_INICIAL = 100;
    
    private static final int NIVEL_INICIAL = 1;
    // XP acumulado necessário para sair do nível 1; o limite cresce a cada nível.
    private static final int XP_BASE_NIVEL = 100;
      
    private Integer id; // Nulo até o usuário ser gravado no banco.
    private String nome;
    private int nivel;
    private int xpTotal;
    private int limiteXpProximoNivel;
    private int energia;
    
    /**
     * Cria um novo usuário, no nível 1, sem XP e com a energia inicial.
     * @param nome - nome do usuário (não pode ser vazio).
     */
    public Usuario(String nome){
        this(nome, 0,ENERGIA_INICIAL);
    }
     
    /**
     * Cria um usuário com progresso já existente. O nível e o limite do
     * próximo nível são calculados a partir do XP, nunca informados de fora,
     * para não ficarem incoerentes.
     * 
     * @param nome Nome do estudante (não pode ser vazio).
     * @param xpTotal XP acumulado (não pode ser negativo). 
     * @param energia Energia atual (tem que estar entre a ENERGIA_MINIMA e a ENERGIA_MAXIMA).
     */
     public Usuario(String nome, int xpTotal, int energia) {
        setNome(nome);
        this.xpTotal = Validacao.exigirNaoNegativo(xpTotal, "XP total");
        this.energia = Validacao.exigirNaFaixa(energia, ENERGIA_MINIMA, ENERGIA_MAXIMA, "Energia");
        this.nivel = NIVEL_INICIAL;
        this.limiteXpProximoNivel = calcularLimiteXp(NIVEL_INICIAL);
        atualizarNivel();
    }
     
     
     /**
      * Altera o nome e rejeita valores vazios.
      * @param nome novo nome (não pode ser vazio)
      */
    public void setNome(String nome) {
        this.nome = Validacao.exigirTextoPreenchido(nome, "Nome do usuário");
    }
   
    /** 
     * Soma XP ao total e verifica se o usuário subiu de nível
     * @param xp    Quantidade de XP ganho (não pode ser negativa).
     * @return true se o usuário subiu de nível e false caso não. 
     */
    public boolean ganharXp(int xp){
        Validacao.exigirNaoNegativo(xp, "XP ganho");
        int nivelAnterior = this.nivel;
        this.xpTotal += xp;
        atualizarNivel();
        return this.nivel > nivelAnterior;
    }
    
    /**
     * Recupera Energia sem ultrapassar a ENERGIA_MAXIMA. 
     * 
     * @param pontos Pontos recuperados (não podem ser negativos)
     */
    public void recuperarEnergia(int pontos){
        Validacao.exigirNaoNegativo(pontos, "Pontos de energia");
        this.energia = Math.min(ENERGIA_MAXIMA, this.energia + pontos);
    }
    
    /** 
     * Reduz a energia do usuário e limita a perda ao limite mínimo de energia.
     * 
     * @param pontos Pontos gastos (não podem ser negativos).
     */
    public void reduzirEnergia(int pontos){
        Validacao.exigirNaoNegativo(pontos,"Pontos de energia");
        this.energia = Math.max(ENERGIA_MINIMA, this.energia - pontos); 
    }
    
    /**
     * Atualiza o nível do usuário conforme seu ganho de XP.
     */
    private void atualizarNivel(){
        while(this.xpTotal >= limiteXpProximoNivel){
            nivel++;
            limiteXpProximoNivel = calcularLimiteXp(nivel);
        }
    }
    
    /**
     * Calcula o XP total necessário para sair do nível informado
     * (progressão: 100, 300, 600, ...).
     *
     * @param nivelAtual nível para o qual se quer o limite
     * @return XP acumulado exigido para alcançar o próximo nível
     */
    private static int calcularLimiteXp(int nivelAtual){
        return XP_BASE_NIVEL * nivelAtual *(nivelAtual + 1)/2;
    }
    
    /**
     * Define o identificador gerado pelo banco. Só pode ser atribuído uma vez.
     *
     * @param id identificador (maior que zero)
     */
    public void setId(int id) {
        this.id = Validacao.exigirIdUnico(this.id, id);
    }

    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
 
    public int getNivel() {
        return nivel;
    }
 
    public int getXpTotal() {
        return xpTotal;
    }
 
    /**
     * XP acumulado em que o nível atual começou (0 no nível 1). Junto com
     * getLimiteXpProximoNivel permite mostrar o progresso dentro do nível
     * sem repetir a fórmula fora desta classe.
     */
    public int getXpInicioNivelAtual() {
        return (nivel == NIVEL_INICIAL) ? 0 : calcularLimiteXp(nivel - 1);
    }

    public int getLimiteXpProximoNivel() {
        return limiteXpProximoNivel;
    }
 
    public int getEnergia() {
        return energia;
    }
    
}