/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

import java.time.LocalDateTime;

/**
 * Representa uma sessão do Modo Foco (Pomodoro) já realizada: quando começou,
 * quanto durou e a qual tarefa o tempo foi dedicado. O cronômetro em si
 * pertence à interface gráfica; esta classe só registra o resultado.
 */
public class SessaoFoco {

    public static final int DURACAO_POMODORO_MINUTOS = 25;
    public static final int DURACAO_MAXIMA_MINUTOS = 240;

    private Integer id; // Nulo até a sessão ser gravada no banco.
    private LocalDateTime dataHoraInicio;
    private int duracaoMinutos;
    private Tarefa tarefa;
    private boolean recompensaAplicada; // Impede que o bônus de XP seja concedido duas vezes.

        /**
     * Cria uma sessão usando a duração padrão Pomodoro (25 minutos).
     *
     * @param dataHoraInicio momento de início (obrigatório)
     * @param tarefa         tarefa estudada (obrigatória)
     */
    public SessaoFoco(LocalDateTime dataHoraInicio, Tarefa tarefa) {
        this(dataHoraInicio, DURACAO_POMODORO_MINUTOS, tarefa);
    }

/**
     * Cria o registro de uma sessão, aplicando as mesmas validações dos setters.
     *
     * @param dataHoraInicio momento de início (obrigatório)
     * @param duracaoMinutos duração de 1 a DURACAO_MAXIMA_MINUTOS
     * @param tarefa         tarefa estudada (obrigatória)
     */
    public SessaoFoco(LocalDateTime dataHoraInicio, int duracaoMinutos, Tarefa tarefa) {
        Validacao.exigirNaoNulo(dataHoraInicio, "Data e hora de início");
        Validacao.exigirNaoNulo(tarefa, "Tarefa da sessão");
        this.dataHoraInicio = dataHoraInicio;
        this.tarefa = tarefa;
        setDuracaoMinutos(duracaoMinutos);
    }

    /**
     * Reconstrói uma sessão já gravada, incluindo o marcador de recompensa,
     * para que o XP não seja concedido de novo. Uso exclusivo da persistência.
     *
     * @param id                 identificador gravado (maior que zero)
     * @param recompensaAplicada se o XP da sessão já foi concedido
     * @return a sessão reconstruída
     */
    public static SessaoFoco restaurar(int id, LocalDateTime dataHoraInicio, int duracaoMinutos,
                                       Tarefa tarefa, boolean recompensaAplicada) {
        SessaoFoco sessao = new SessaoFoco(dataHoraInicio, duracaoMinutos, tarefa);
        sessao.setId(id);
        sessao.recompensaAplicada = recompensaAplicada;
        return sessao;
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

    /**
     * Informa se o XP desta sessão já foi concedido (somente leitura; quem
     * marca é o MotorGamificacao). Usado pela persistência.
     */
    public boolean recompensaFoiAplicada() {
        return recompensaAplicada;
    }

    /** Ajusta a duração (1 a DURACAO_MAXIMA_MINUTOS); rejeita valor fora da faixa e mantém o anterior. */
    public void setDuracaoMinutos(int duracaoMinutos) {
        this.duracaoMinutos = Validacao.exigirNaFaixa(
                duracaoMinutos, 1, DURACAO_MAXIMA_MINUTOS, "Duração da sessão");
    }

    // Uso restrito ao pacote: apenas o motor de gamificação controla este marcador.
    boolean isRecompensaAplicada() {
        return recompensaAplicada;
    }

    void marcarRecompensaAplicada() {
        recompensaAplicada = true;
    }

    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public Tarefa getTarefa() {
        return tarefa;
    }
}
