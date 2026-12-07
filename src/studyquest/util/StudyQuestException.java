package studyquest.util;

/**
 * Exceção própria do sistema StudyQuest para erros de infraestrutura ou regras gerais.
 */
public class StudyQuestException extends RuntimeException {

    public StudyQuestException(String mensagem) {
        super(mensagem);
    }

    public StudyQuestException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}