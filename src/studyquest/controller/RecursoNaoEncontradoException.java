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

/**
 * Exceção lançada quando um registro (usuário, disciplina ou tarefa) não é encontrado pelo ID.
 * Herda de RegraNegocioException para ser repassada automaticamente pelo BaseController.
 */
public class RecursoNaoEncontradoException extends RegraNegocioException{
    /**
     * Construtor com mensagem informando qual recurso não foi localizado.
     * @param mensagem Descrição detalhada com o recurso e o ID buscado.
     */
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
