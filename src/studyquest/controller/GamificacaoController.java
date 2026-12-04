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

import studyquest.controller.repositorio.GerenciadorTransacao;
import studyquest.controller.repositorio.TarefaRepositorio;
import studyquest.controller.repositorio.UsuarioRepositorio;
import java.time.LocalDateTime;
import studyquest.model.MotorGamificacao;
import studyquest.model.SessaoFoco;
import studyquest.model.Tarefa;
import studyquest.model.Usuario;

/**
 * Combina o MotorGamificacao para aplicar as recompensas (XP/Energia) e detectar a subida de nível.
 */
public class GamificacaoController extends BaseController{
    private final UsuarioRepositorio usuarioRepositorio;
    private final TarefaRepositorio tarefaRepositorio;
    private final GerenciadorTransacao transacao;

    /**
     * Construtor que injeta as dependências de repositório.
     * @param usuarioRepositorio Repositório de usuários.
     * @param tarefaRepositorio Repositório de tarefas.
     * @param transacao Gerenciador que garante gravação conjunta de usuário e tarefa.
     * @throws IllegalArgumentException se alguma dependência não for informada.
     */
    public GamificacaoController(UsuarioRepositorio usuarioRepositorio, TarefaRepositorio tarefaRepositorio,
                                 GerenciadorTransacao transacao) {
        if (usuarioRepositorio == null) {
            throw new IllegalArgumentException("Repositório de usuários é obrigatório.");
        }
        if (tarefaRepositorio == null) {
            throw new IllegalArgumentException("Repositório de tarefas é obrigatório.");
        }
        this.usuarioRepositorio = usuarioRepositorio;
        this.tarefaRepositorio = tarefaRepositorio;
        if (transacao == null) {
            throw new IllegalArgumentException("Gerenciador de transação é obrigatório.");
        }
        this.transacao = transacao;
    }

    /**
     * Aplica as recompensas pela conclusão de uma tarefa.
     * @param usuarioId ID do estudante.
     * @param tarefaId ID da tarefa concluída.
     * @return DTO com o resumo da recompensa aplicada.
     */
    public ResultadoRecompensa aplicarRecompensaTarefa(int usuarioId, int tarefaId) {
        // Usuário e tarefa são gravados juntos: se uma gravação falhar, nenhuma vale.
        return executar(() -> transacao.executar(() -> {
            Usuario usuario = usuarioRepositorio.buscarPorId(usuarioId);
            if (usuario == null) {
                throw new RecursoNaoEncontradoException("Usuário não encontrado (ID: " + usuarioId + ").");
            }
            Tarefa tarefa = tarefaRepositorio.buscarPorId(tarefaId);
            if (tarefa == null) {
                throw new RecursoNaoEncontradoException("Tarefa não encontrada (ID: " + tarefaId + ").");
            }

            int xpPrevisto = MotorGamificacao.calcularXpTarefa(tarefa);
            int energiaAntes = usuario.getEnergia();

            boolean subiuNivel = MotorGamificacao.aplicarConclusaoTarefa(usuario, tarefa);

            usuarioRepositorio.atualizar(usuarioId, usuario);
            tarefaRepositorio.atualizar(tarefaId, tarefa);

            int variacaoEnergia = usuario.getEnergia() - energiaAntes;
            return new ResultadoRecompensa(
                    xpPrevisto, variacaoEnergia, usuario.getEnergia(), usuario.getNivel(), subiuNivel);
        }));
    }

    /**
     * Conclui a tarefa e aplica a recompensa numa única transação: a tarefa
     * nunca fica concluída sem recompensa (nem o contrário) se algo falhar.
     * @param usuarioId ID do estudante.
     * @param tarefaId ID da tarefa.
     * @param dataConclusao Momento da conclusão.
     * @return Resumo da recompensa aplicada.
     */
    public ResultadoRecompensa concluirTarefaComRecompensa(int usuarioId, int tarefaId, LocalDateTime dataConclusao) {
        return executar(() -> transacao.executar(() -> {
            Tarefa tarefa = tarefaRepositorio.buscarPorId(tarefaId);
            if (tarefa == null) {
                throw new RecursoNaoEncontradoException("Tarefa não encontrada (ID: " + tarefaId + ").");
            }
            tarefa.concluir(dataConclusao);
            tarefaRepositorio.atualizar(tarefaId, tarefa);
            return aplicarRecompensaTarefa(usuarioId, tarefaId);
        }));
    }

    /**
     * Aplica as recompensas por uma sessão de foco realizada.
     * @param usuarioId ID do estudante.
     * @param sessao Objeto da sessão de foco concluída.
     * @return DTO com o resumo da recompensa aplicada.
     */
    public ResultadoRecompensa aplicarRecompensaSessaoFoco(int usuarioId, SessaoFoco sessao) {
        return executar(() -> {
            Usuario usuario = usuarioRepositorio.buscarPorId(usuarioId);
            if (usuario == null) {
                throw new RecursoNaoEncontradoException("Usuário não encontrado (ID: " + usuarioId + ").");
            }

            int xpPrevisto = MotorGamificacao.calcularXpFoco(sessao);
            boolean subiuNivel = MotorGamificacao.aplicarSessaoFoco(usuario, sessao);

            usuarioRepositorio.atualizar(usuarioId, usuario);

            return new ResultadoRecompensa(
                    xpPrevisto, 0, usuario.getEnergia(), usuario.getNivel(), subiuNivel);
        });
    }

    /**
     * Simula o cálculo de XP de uma tarefa sem alterar o estado.
     * @param tarefaId ID da tarefa.
     * @return Quantidade de XP que a tarefa irá gerar.
     */
    public int simularXpTarefa(int tarefaId) {
        return executar(() -> {
            Tarefa tarefa = tarefaRepositorio.buscarPorId(tarefaId);
            if (tarefa == null) {
                throw new RecursoNaoEncontradoException("Tarefa não encontrada (ID: " + tarefaId + ").");
            }
            return MotorGamificacao.calcularXpTarefa(tarefa);
        });
    }
}
