package studyquest.controller;

/**
 * Exceção lançada quando um registro (usuário, disciplina ou tarefa) não é encontrado pelo ID.
 * Herda de RegraNegocioException para ser repassada automaticamente pelo BaseController.
 *
 * @author Nicolli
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
