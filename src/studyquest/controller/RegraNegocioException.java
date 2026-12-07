package studyquest.controller;

/**
 * Exceção lançada quando uma regra de negócio ou validação de entrada falha na camada de controle.
 *
 * @author Nicolli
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
