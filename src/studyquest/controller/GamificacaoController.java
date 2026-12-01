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

import studyquest.controller.repositorio.TarefaRepositorio;
import studyquest.controller.repositorio.UsuarioRepositorio;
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

    /**
     * Construtor que injeta as dependências de repositório.
     * @param usuarioRepositorio Repositório de usuários.
     * @param tarefaRepositorio Repositório de tarefas.
     * @throws IllegalArgumentException se algum repositório não for encontrado.
     */
    public GamificacaoController(UsuarioRepositorio usuarioRepositorio, TarefaRepositorio tarefaRepositorio) {
        if (usuarioRepositorio == null) {
            throw new IllegalArgumentException("Repositório de usuários é obrigatório.");
        }
        if (tarefaRepositorio == null) {
            throw new IllegalArgumentException("Repositório de tarefas é obrigatório.");
        }
        this.usuarioRepositorio = usuarioRepositorio;
        this.tarefaRepositorio = tarefaRepositorio;
    }

    /**
     * Aplica as recompensas pela conclusão de uma tarefa.
     * @param usuarioId ID do estudante.
     * @param tarefaId ID da tarefa concluída.
     * @return DTO com o resumo da recompensa aplicada.
     */
    public ResultadoRecompensa aplicarRecompensaTarefa(int usuarioId, int tarefaId) {
        return executar(() -> {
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
        });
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
