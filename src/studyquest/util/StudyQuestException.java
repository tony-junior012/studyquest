/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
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