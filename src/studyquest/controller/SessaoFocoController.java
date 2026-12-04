/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package studyquest.controller;

/**
 *
 * @author Nicolli
 */

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import studyquest.controller.repositorio.GerenciadorTransacao;
import studyquest.controller.repositorio.SessaoFocoRepositorio;
import studyquest.controller.repositorio.TarefaRepositorio;
import studyquest.model.SessaoFoco;
import studyquest.model.Tarefa;

/**
 * Registra as sessões do Modo Foco (Pomodoro) e converte a duração em XP para o usuário.
 */     
public class SessaoFocoController extends BaseController{
    private final SessaoFocoRepositorio sessaoFocoRepositorio;
    private final TarefaRepositorio tarefaRepositorio;
    private final GamificacaoController gamificacaoController;
    private final GerenciadorTransacao transacao;
    
    /**
     * Construtor que injeta as dependências de repositório e o controlador de gamificação.
     * @param sessaoFocoRepositorio Repositório de sessões de foco.
     * @param tarefaRepositorio Repositório de tarefas.
     * @param gamificacaoController Controlador para aplicar recompensas.
     * @param transacao Gerenciador que grava a sessão e o XP do usuário juntos.
     * @throws IllegalArgumentException se alguma dependência for nula.
     */
    public SessaoFocoController(SessaoFocoRepositorio sessaoFocoRepositorio, TarefaRepositorio tarefaRepositorio,
                                GamificacaoController gamificacaoController, GerenciadorTransacao transacao) {
        if (sessaoFocoRepositorio == null) {
            throw new IllegalArgumentException("Repositório de sessões de foco é obrigatório.");
        }
        if (tarefaRepositorio == null) {
            throw new IllegalArgumentException("Repositório de tarefas é obrigatório.");
        }
        if (gamificacaoController == null) {
            throw new IllegalArgumentException("Controlador de gamificação é obrigatório.");
        }
        this.sessaoFocoRepositorio = sessaoFocoRepositorio;
        this.tarefaRepositorio = tarefaRepositorio;
        this.gamificacaoController = gamificacaoController;
        if (transacao == null) {
            throw new IllegalArgumentException("Gerenciador de transação é obrigatório.");
        }
        this.transacao = transacao;
    }

    /**
     * Registra uma sessão padrão de 25 minutos encerrada.
     * @param usuarioId ID do estudante.
     * @param tarefaId ID da tarefa vinculada.
     * @return Resultado da recompensa aplicada.
     */
    public ResultadoRecompensa registrarPomodoroPadrao(int usuarioId, int tarefaId) {
        LocalDateTime inicio = LocalDateTime.now().minusMinutes(SessaoFoco.DURACAO_POMODORO_MINUTOS);
        return registrarSessaoEConverterXp(usuarioId, tarefaId, inicio, SessaoFoco.DURACAO_POMODORO_MINUTOS);
    }

    /**
     * Registra uma sessão com parâmetros específicos e converte em XP.
     * @param usuarioId ID do estudante.
     * @param tarefaId ID da tarefa vinculada.
     * @param dataHoraInicio Momento de início da sessão.
     * @param duracaoMinutos Duração em minutos.
     * @return Resultado da recompensa aplicada.
     */
    public ResultadoRecompensa registrarSessaoEConverterXp(int usuarioId, int tarefaId, LocalDateTime dataHoraInicio, int duracaoMinutos) {
        // XP do usuário e registro da sessão são gravados juntos (commit único ou rollback).
        return executar(() -> transacao.executar(() -> {
            Tarefa tarefa = tarefaRepositorio.buscarPorId(tarefaId);
            if (tarefa == null) {
                throw new RecursoNaoEncontradoException("Tarefa não encontrada (ID: " + tarefaId + ").");
            }

            SessaoFoco sessao = new SessaoFoco(dataHoraInicio, duracaoMinutos, tarefa);
            ResultadoRecompensa recompensa = gamificacaoController.aplicarRecompensaSessaoFoco(usuarioId, sessao);
            sessaoFocoRepositorio.inserir(sessao);

            return recompensa;
        }));
    }

    /**
     * Lista as sessões de foco dedicadas a uma tarefa.
     * @param tarefaId ID da tarefa.
     * @return Lista de sessões encontradas.
     */
    public List<SessaoFoco> listarPorTarefa(int tarefaId) {
        return executar(() -> sessaoFocoRepositorio.listarPorTarefa(tarefaId));
    }

    /**
     * Lista sessões realizadas em um período.
     * @param inicio Data e hora de início.
     * @param fim Data e hora de término.
     * @return Lista de sessões no período.
     */
    public List<SessaoFoco> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return executar(() -> sessaoFocoRepositorio.listarPorPeriodo(inicio, fim));
    }

    /**
     * Lista as sessões de um usuário em um período (mais recentes primeiro).
     * @param usuarioId ID do estudante.
     * @param inicio Início do período (inclusivo).
     * @param fim Fim do período (exclusivo).
     * @return Sessões encontradas.
     */
    public List<SessaoFoco> listarPorUsuarioEPeriodo(int usuarioId, LocalDateTime inicio, LocalDateTime fim) {
        return executar(() -> sessaoFocoRepositorio.listarPorUsuarioEPeriodo(usuarioId, inicio, fim));
    }

    /**
     * Lista as sessões de um usuário entre duas datas de calendário, incluindo
     * os dois dias inteiros (de 00:00 da data inicial até o fim da data final).
     * @param usuarioId ID do estudante.
     * @param dataInicial Primeiro dia do período.
     * @param dataFinal Último dia do período (não pode ser anterior ao primeiro).
     * @return Sessões encontradas (mais recentes primeiro).
     */
    public List<SessaoFoco> listarPorUsuarioEDatas(int usuarioId, LocalDate dataInicial, LocalDate dataFinal) {
        if (dataInicial == null || dataFinal == null) {
            throw new RegraNegocioException("Informe a data inicial e a data final do período.");
        }
        if (dataFinal.isBefore(dataInicial)) {
            throw new RegraNegocioException("A data final do período não pode ser anterior à data inicial.");
        }
        // Intervalo semiaberto [início, dia seguinte ao fim) sobre a coluna DATETIME.
        return listarPorUsuarioEPeriodo(usuarioId, dataInicial.atStartOfDay(), dataFinal.plusDays(1).atStartOfDay());
    }
    
}
