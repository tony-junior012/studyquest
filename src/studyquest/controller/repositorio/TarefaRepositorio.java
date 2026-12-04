/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package studyquest.controller.repositorio;

/**
 *
 * @author Nicolli
 */

import java.util.List;
import studyquest.model.Status;
import studyquest.model.Tarefa;

/**
 * Define os contratos de persistência e busca para Tarefa.
 */
public interface TarefaRepositorio {
    /** Salva uma nova tarefa pertencente ao usuário informado (tarefas de Lazer podem não ter disciplina). */
    int inserir(int usuarioId, Tarefa tarefa);
    
    /** Atualiza o estado, dados ou conclusão de uma tarefa existente. */
    void atualizar(int id, Tarefa tarefa);
    
    /** Busca uma tarefa pelo seu identificador. */
    Tarefa buscarPorId(int id);
    
    /** Lista todas as tarefas associadas a uma disciplina específica. */
    List<Tarefa> listarPorDisciplina(int disciplinaId);
    
    /** Filtra tarefas com base no seu status atual (Pendente, Concluída, etc.). */
    List<Tarefa> listarPorStatus(String status);
    
    /** Lista as tarefas de um usuário, ordenadas pelo prazo. */
    List<Tarefa> listarPorUsuario(int usuarioId);

    /**
     * Lista as tarefas de um usuário aplicando filtros opcionais.
     * @param usuarioId dono das tarefas
     * @param disciplinaId disciplina, ou null para todas
     * @param status status, ou null para todos
     */
    List<Tarefa> filtrar(int usuarioId, Integer disciplinaId, Status status);

    /** Lista todas as tarefas registradas no sistema. */
    List<Tarefa> listarTodas();
    
    /** Remove uma tarefa do sistema. */
    void excluir(int id);
}
