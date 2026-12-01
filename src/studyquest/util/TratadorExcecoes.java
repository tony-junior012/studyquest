/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package studyquest.util;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Centraliza o tratamento e a formatação de mensagens de erro do sistema.
 */
public final class TratadorExcecoes {

    private static final DateTimeFormatter FORMATO_LOG =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private TratadorExcecoes() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * Converte qualquer exceção em uma mensagem amigável e registra o log no console de erro.
     *
     * @param erro exceção capturada
     * @return mensagem formatada para exibição ao usuário
     */
    public static String tratar(Throwable erro) {
        String mensagemAmigavel;

        if (erro instanceof IllegalArgumentException) {
            mensagemAmigavel = "Dado inválido: " + erro.getMessage();
        } else if (erro instanceof IllegalStateException) {
            mensagemAmigavel = "Operação não permitida no estado atual: " + erro.getMessage();
        } else if (erro instanceof SQLException) {
            mensagemAmigavel = "Erro de banco de dados. Verifique a conexão e tente novamente.";
        } else if (erro instanceof StudyQuestException) {
            mensagemAmigavel = "Erro no StudyQuest: " + erro.getMessage();
        } else {
            mensagemAmigavel = "Erro inesperado: " + erro.getMessage();
        }

        registrarLog(erro, mensagemAmigavel);
        return mensagemAmigavel;
    }

    private static void registrarLog(Throwable erro, String mensagemAmigavel) {
        String timestamp = LocalDateTime.now().format(FORMATO_LOG);
        System.err.println("[" + timestamp + "] [" + erro.getClass().getSimpleName() + "] " + mensagemAmigavel);
    }
}