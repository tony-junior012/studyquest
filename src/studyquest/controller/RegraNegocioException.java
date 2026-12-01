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
 * Exceção lançada quando uma regra de negócio ou validação de entrada falha na camada de controle.
 */
public class RegraNegocioException extends RuntimeException{
    /**
     * Construtor com mensagem descritiva do erro.
     * @param mensagem Descrição do problema ocorrido.
     */
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }

    /**
     * Construtor com mensagem descritiva e a exceção original que causou o erro.
     * @param mensagem Descrição do problema ocorrido.
     * @param causa Exceção original capturada.
     */
    public RegraNegocioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
