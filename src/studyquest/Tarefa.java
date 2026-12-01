/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest;

import java.time.LocalDateTime;

/**
 * @author Ana Carolina
 * 
 * Representa uma missão com prazo dentro do sistema. É o núcleo de
 * controle de atividades: controla o ciclo de vida (Pendente, Atrasada,
 * Concluída) e guarda a evidência (caminho/URL). Garante que os dados
 * essenciais sejam válidos e protege tarefas concluídas contra alterações.
 */
public class Tarefa {

    public static final String CATEGORIA_ESTUDO = "Estudo";
    public static final String CATEGORIA_LAZER = "Lazer";

    public static final String STATUS_PENDENTE = "Pendente";
    public static final String STATUS_ATRASADA = "Atrasada";
    public static final String STATUS_CONCLUIDA = "Concluída";

    public static final int DIFICULDADE_MINIMA = 1;
    public static final int DIFICULDADE_MAXIMA = 5;

    private String titulo;
    private String descricao;
    private Disciplina disciplina;       // Obrigatória em Estudo; opcional em Lazer.
    private LocalDateTime dataLimite;
    private LocalDateTime dataConclusao; // Nula até a tarefa ser concluída.
    private int dificuldade;
    private String categoria;
    private String status;
    private String evidencia;            // Nula quando não há evidência registrada.
    private boolean recompensaAplicada;  // Evita conceder XP/Energia duas vezes.

    /**
     * Cria uma tarefa Pendente, aplicando as mesmas validações dos setters.
     * Se algum dado for inválido, a criação é recusada.
     *
     * @param titulo      título da tarefa (não pode ser vazio)
     * @param descricao   descrição da missão (opcional; nulo vira texto vazio)
     * @param disciplina  disciplina associada (obrigatória se a categoria for Estudo)
     * @param dataLimite  data e hora limite para a conclusão (obrigatória)
     * @param dificuldade nível de dificuldade da tarefa (de 1 a 5)
     * @param categoria   categoria da tarefa (Estudo ou Lazer)
     */
    public Tarefa(String titulo, String descricao, Disciplina disciplina,
                  LocalDateTime dataLimite, int dificuldade, String categoria) {
        validarCategoria(categoria);
        validarDisciplinaDaCategoria(disciplina, categoria);
        this.categoria = categoria;
        this.disciplina = disciplina;
        this.status = STATUS_PENDENTE;

        setTitulo(titulo);
        setDescricao(descricao);
        setDataLimite(dataLimite);
        setDificuldade(dificuldade);
    }

    /** Altera o título; rejeita valor vazio e mantém o anterior. */
    public void setTitulo(String titulo) {
        this.titulo = Validacao.exigirTextoPreenchido(titulo, "Título da tarefa");
    }

    /** Altera a descrição; texto nulo é tratado como descrição vazia. */
    public void setDescricao(String descricao) {
        this.descricao = (descricao == null) ? "" : descricao.trim();
    }

    /** Altera a disciplina; tarefas de Estudo não aceitam disciplina nula. */
    public void setDisciplina(Disciplina disciplina) {
        validarDisciplinaDaCategoria(disciplina, this.categoria);
        this.disciplina = disciplina;
    }

    /** Altera o prazo limite; rejeita nulo e tarefa concluída, mantendo o anterior. */
    public void setDataLimite(LocalDateTime dataLimite) {
        Validacao.exigirNaoNulo(dataLimite, "Data limite");
        exigirNaoConcluida();
        this.dataLimite = dataLimite;
    }

    /** Altera a dificuldade (1 a 5); rejeita tarefa concluída, pois o XP já foi definido. */
    public void setDificuldade(int dificuldade) {
        exigirNaoConcluida();
        this.dificuldade = Validacao.exigirNaFaixa(
                dificuldade, DIFICULDADE_MINIMA, DIFICULDADE_MAXIMA, "Dificuldade");
    }

    /** Altera a categoria; rejeita valor desconhecido, tarefa concluída ou Estudo sem disciplina. */
    public void setCategoria(String categoria) {
        exigirNaoConcluida();
        validarCategoria(categoria);
        validarDisciplinaDaCategoria(this.disciplina, categoria);
        this.categoria = categoria;
    }

    /**
    * Registra ou remove a evidência (caminho ou URL).
    * Passar null limpa a evidência atual; texto em branco continua sendo rejeitado.
    */
    public void setEvidencia(String caminhoOuUrl) {
        if (caminhoOuUrl == null) {
            this.evidencia = null;
            return;
        }
        this.evidencia = Validacao.exigirTextoPreenchido(caminhoOuUrl, "Evidência");
    }

    /**
     * Atualiza o status comparando o prazo com o momento atual: Atrasada se o
     * prazo foi ultrapassado, senão Pendente. Não faz nada se já estiver Concluída.
     *
     * @param agora data e hora do momento atual (obrigatória)
     */
    public void atualizarStatus(LocalDateTime agora) {
        Validacao.exigirNaoNulo(agora, "Data e hora atuais");
        if (estaConcluida()) {
            return;
        }
        status = agora.isAfter(dataLimite) ? STATUS_ATRASADA : STATUS_PENDENTE;
    }

    /**
     * Conclui a tarefa registrando a data de término; depois disso, prazo,
     * dificuldade e categoria não podem mais ser alterados.
     *
     * @param dataConclusao data e hora em que a tarefa foi terminada (obrigatória)
     * @throws IllegalStateException se a tarefa já estiver concluída
     */
    public void concluir(LocalDateTime dataConclusao) {
        Validacao.exigirNaoNulo(dataConclusao, "Data de conclusão");
        if (estaConcluida()) {
            throw new IllegalStateException("A tarefa já foi concluída.");
        }
        this.dataConclusao = dataConclusao;
        this.status = STATUS_CONCLUIDA;
    }

    public boolean estaConcluida() {
        return STATUS_CONCLUIDA.equals(status);
    }

    /** Retorna true somente se estiver concluída e sem ultrapassar o prazo. */
    public boolean foiConcluidaNoPrazo() {
        return estaConcluida() && !dataConclusao.isAfter(dataLimite);
    }

    public boolean temEvidencia() {
        return evidencia != null;
    }

    // Uso restrito ao pacote: só o motor de gamificação controla este marcador.
    boolean isRecompensaAplicada() {
        return recompensaAplicada;
    }

    void marcarRecompensaAplicada() {
        recompensaAplicada = true;
    }

    private void exigirNaoConcluida() {
        if (estaConcluida()) {
            throw new IllegalStateException("Tarefa concluída não pode mais ser alterada neste dado.");
        }
    }

    private static void validarCategoria(String categoria) {
        if (!CATEGORIA_ESTUDO.equals(categoria) && !CATEGORIA_LAZER.equals(categoria)) {
            throw new IllegalArgumentException(
                    "Categoria deve ser " + CATEGORIA_ESTUDO + " ou " + CATEGORIA_LAZER + ".");
        }
    }

    private static void validarDisciplinaDaCategoria(Disciplina disciplina, String categoria) {
        if (disciplina == null && CATEGORIA_ESTUDO.equals(categoria)) {
            throw new IllegalArgumentException("Tarefa de Estudo exige uma disciplina vinculada.");
        }
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Disciplina getDisciplina() {
        return disciplina;
    }

    public LocalDateTime getDataLimite() {
        return dataLimite;
    }

    public LocalDateTime getDataConclusao() {
        return dataConclusao;
    }

    public int getDificuldade() {
        return dificuldade;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getStatus() {
        return status;
    }

    public String getEvidencia() {
        return evidencia;
    }
}