/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Representa uma missão com prazo dentro do sistema. É o núcleo de
 * controle de atividades: controla o ciclo de vida (Pendente, Atrasada,
 * Concluída) e guarda a evidência (como objeto Evidencia). Garante que os dados
 * essenciais sejam válidos e protege tarefas concluídas contra alterações.
 */
public class Tarefa {

    // Constantes antigas mantidas para compatibilidade (valores textuais).
    public static final String CATEGORIA_ESTUDO = Categoria.ESTUDO.getValor();
    public static final String CATEGORIA_LAZER = Categoria.LAZER.getValor();
    public static final String STATUS_PENDENTE = Status.PENDENTE.getValor();
    public static final String STATUS_ATRASADA = Status.ATRASADA.getValor();
    public static final String STATUS_CONCLUIDA = Status.CONCLUIDA.getValor();

    public static final int DIFICULDADE_MINIMA = 1;
    public static final int DIFICULDADE_MAXIMA = 5;

    private Integer id;                  // Nulo até a tarefa ser gravada no banco.
    private String titulo;
    private String descricao;
    private Disciplina disciplina;       // Obrigatória em Estudo; opcional em Lazer.
    private LocalDateTime dataLimite;
    private LocalDateTime dataConclusao; // Nula até a tarefa ser concluída.
    private Dificuldade dificuldade;
    private Categoria categoria;
    private Status status;
    private Evidencia evidencia;            // Nula quando não há evidência registrada.
    private boolean recompensaAplicada;  // Evita conceder XP/Energia duas vezes.

    /**
     * Cria uma tarefa Pendente, aplicando as mesmas validações dos setters.
     */
    public Tarefa(String titulo, String descricao, Disciplina disciplina,
                  LocalDateTime dataLimite, int dificuldade, String categoria) {
        this(titulo, descricao, disciplina, dataLimite, Dificuldade.deValor(dificuldade), Categoria.deTexto(categoria));
    }

    public Tarefa(String titulo, String descricao, Disciplina disciplina,
                  LocalDateTime dataLimite, int dificuldade, Categoria categoria) {
        this(titulo, descricao, disciplina, dataLimite, Dificuldade.deValor(dificuldade), categoria);
    }

    public Tarefa(String titulo, String descricao, Disciplina disciplina,
                  LocalDateTime dataLimite, Dificuldade dificuldade, String categoria) {
        this(titulo, descricao, disciplina, dataLimite, dificuldade, Categoria.deTexto(categoria));
    }

    public Tarefa(String titulo, String descricao, Disciplina disciplina,
                  LocalDateTime dataLimite, Dificuldade dificuldade, Categoria categoria) {
        validarCategoria(categoria);
        validarDisciplinaDaCategoria(disciplina, categoria);
        this.categoria = categoria;
        this.disciplina = disciplina;
        this.status = Status.PENDENTE;
        this.dificuldade = dificuldade;

        setTitulo(titulo);
        setDescricao(descricao);
        setDataLimite(dataLimite);
        // dificuldade já validada pelo enum; manter faixa
        if (dificuldade == null) {
            throw new IllegalArgumentException("Dificuldade é obrigatória.");
        }
    }

    /**
     * Reconstrói uma tarefa já gravada, com o estado salvo no banco. Uso
     * exclusivo da camada de persistência: as regras de coerência continuam
     * valendo (concluída exige data de conclusão; recompensa só em concluída).
     *
     * @param id                 identificador gravado (maior que zero)
     * @param dataConclusao      data de conclusão, ou null se não concluída
     * @param status             status gravado
     * @param evidencia          caminho/URL, ou null se não houver
     * @param recompensaAplicada se XP/Energia já foram concedidos por esta tarefa
     * @return a tarefa reconstruída
     */
    public static Tarefa restaurar(int id, String titulo, String descricao, Disciplina disciplina,
                                   LocalDateTime dataLimite, LocalDateTime dataConclusao,
                                   Dificuldade dificuldade, Categoria categoria, Status status,
                                   String evidencia, boolean recompensaAplicada) {
        Tarefa tarefa = new Tarefa(titulo, descricao, disciplina, dataLimite, dificuldade, categoria);
        tarefa.setId(id);
        tarefa.setEvidencia(evidencia);
        Validacao.exigirNaoNulo(status, "Status");
        if (status == Status.CONCLUIDA) {
            tarefa.concluir(dataConclusao);
        } else if (dataConclusao != null) {
            throw new IllegalArgumentException("Tarefa não concluída não pode ter data de conclusão.");
        } else {
            tarefa.status = status;
        }
        if (recompensaAplicada) {
            if (!tarefa.estaConcluida()) {
                throw new IllegalStateException("Só tarefa concluída pode ter recompensa aplicada.");
            }
            tarefa.marcarRecompensaAplicada();
        }
        return tarefa;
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

    /** Altera a dificuldade (1 a 5); rejeita tarefa concluída. */
    public void setDificuldade(int dificuldade) {
        setDificuldade(Dificuldade.deValor(dificuldade));
    }

    public void setDificuldade(Dificuldade dificuldade) {
        exigirNaoConcluida();
        if (dificuldade == null) {
            throw new IllegalArgumentException("Dificuldade é obrigatória.");
        }
        this.dificuldade = dificuldade;
    }

    /** Altera a categoria; rejeita valor desconhecido, tarefa concluída ou Estudo sem disciplina. */
    public void setCategoria(String categoria) {
        setCategoria(Categoria.deTexto(categoria));
    }

    public void setCategoria(Categoria categoria) {
        exigirNaoConcluida();
        validarCategoria(categoria);
        validarDisciplinaDaCategoria(this.disciplina, categoria);
        this.categoria = categoria;
    }

    /**
     * Registra ou remove a evidência (caminho de arquivo ou URL).
     * Passar null limpa a evidência atual; texto em branco continua sendo rejeitado.
     *
     * @param caminhoOuUrl caminho/URL da evidência, ou null para remover
     */
    public void setEvidencia(String caminhoOuUrl) {
        this.evidencia = (caminhoOuUrl == null) ? null : new Evidencia(caminhoOuUrl);
    }

    /**
     * Atualiza o status comparando o prazo com o momento atual.
     */
    public void atualizarStatus(LocalDateTime agora) {
        Validacao.exigirNaoNulo(agora, "Data e hora atuais");
        if (estaConcluida()) {
            return;
        }
        status = agora.isAfter(dataLimite) ? Status.ATRASADA : Status.PENDENTE;
    }

    /**
     * Conclui a tarefa registrando a data de término.
     */
    public void concluir(LocalDateTime dataConclusao) {
        Validacao.exigirNaoNulo(dataConclusao, "Data de conclusão");
        if (estaConcluida()) {
            throw new IllegalStateException("A tarefa já foi concluída.");
        }
        this.dataConclusao = dataConclusao;
        this.status = Status.CONCLUIDA;
    }

    public boolean estaConcluida() {
        return Status.CONCLUIDA.equals(status);
    }

    /** Retorna true somente se estiver concluída e sem ultrapassar o prazo. */
    public boolean foiConcluidaNoPrazo() {
        return estaConcluida() && !dataConclusao.isAfter(dataLimite);
    }

    public boolean temEvidencia() {
        return evidencia != null;
    }

    /**
     * Informa se XP/Energia desta tarefa já foram concedidos (somente leitura;
     * quem marca é o MotorGamificacao). Usado pela persistência.
     */
    public boolean recompensaFoiAplicada() {
        return recompensaAplicada;
    }

    // Uso restrito ao pacote.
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

    private static void validarCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("Categoria é obrigatória.");
        }
    }

    private static void validarDisciplinaDaCategoria(Disciplina disciplina, Categoria categoria) {
        if (disciplina == null && Categoria.ESTUDO.equals(categoria)) {
            throw new IllegalArgumentException("Tarefa de Estudo exige uma disciplina vinculada.");
        }
    }

    // Getters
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

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public int getDificuldadeValor() {
        return dificuldade.getValor();
    }

    public Categoria getCategoria() {
        return categoria;
    }

    // Compatibilidade: retorna o valor textual da categoria.
    public String getCategoriaTexto() {
        return categoria == null ? null : categoria.getValor();
    }

    public Status getStatus() {
        return status;
    }

    // Compatibilidade: retorna o valor textual do status.
    public String getStatusTexto() {
        return status == null ? null : status.getValor();
    }

    public Evidencia getEvidencia() {
        return evidencia;
    }

    // Compatibilidade: retorna o caminho/URL como String.
    public String getEvidenciaTexto() {
        return evidencia == null ? null : evidencia.getCaminhoOuUrl();
    }

    // Alias antigo esperado por código legado.
    public String getEvidenciaString() {
        return getEvidenciaTexto();
    }
}