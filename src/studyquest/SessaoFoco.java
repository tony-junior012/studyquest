/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest;

import java.time.LocalDateTime;

/**
 * Representa uma sessão do Modo Foco (Pomodoro) já realizada: quando começou,
 * quanto durou e a qual tarefa o tempo foi dedicado. O cronômetro em si
 * pertence à interface gráfica; esta classe só registra o resultado.
 */
public class SessaoFoco {

    public static final int DURACAO_POMODORO_MINUTOS = 25;
    public static final int DURACAO_MAXIMA_MINUTOS = 240;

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
