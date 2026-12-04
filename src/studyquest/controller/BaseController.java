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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.function.Supplier;
import studyquest.util.StudyQuestException;
 
/** 
 * Superclasse abstrata que centraliza o tratamento de exceções e a conversão de dados para todos os controllers.
 */
public abstract class BaseController {
    // Define o padrão de formatação de data e hora usado nas telas.
    // STRICT: datas inexistentes (ex.: 31/02) são rejeitadas em vez de ajustadas para o último dia do mês.
    public static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    
    /** 
     * Executa uma lógica de negócio protegida por um bloco try-catch.
     * Captura erros internos e os converte em RegraNegocioException.
     */
    protected <T> T executar(Supplier<T> acao) {
        try {
            //Tenta executar a operação passada como parâmetro.
            return acao.get();
        } catch (RegraNegocioException e) {
            // Repassa exceções de negócio já tratadas sem modificações.
            throw e;
        } catch (StudyQuestException e) {
            // Falhas de banco/infraestrutura já trazem mensagem compreensível: repassa sem alterar.
            throw e;
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Converte erros de validação do modelo em exceções da camada de controle.
            throw new RegraNegocioException(e.getMessage(), e);
        } catch (Exception e) {
            // Captura qualquer outro erro inesperado e gera uma mensagem. 
            throw new RegraNegocioException("Erro inesperado ao processar a operação: " 
                + e.getMessage(), e);
        }
    }
    
    /**
     * Variante do método executar para operações que não retornam nenhum valor (void)
     */
    protected void executarVoid(Runnable acao) {
        executar(() -> {
            acao.run();
            return null;
        });
    }
    
    /**
     *Converte um texto da interface gráfica para um número inteiro. 
     */
    protected int converterInteiro(String texto, String nomeCampo) {
        // Verifica se o texto está vazio ou nulo.
        if (texto == null || texto.trim().isEmpty()) {
            throw new RegraNegocioException(nomeCampo + " deve ser informado.");
        }
        try {
            // Tenta transformar o texto limpo em um número inteiro. 
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            // Lança erro caso o tetxto não seja um número válido.
            throw new RegraNegocioException(nomeCampo + " deve ser um número inteiro válido.");
        }
    }

    /** 
     * Converte um texto da interface gráfica para um objeto LocalDateTime.
     */
    protected LocalDateTime converterDataHora(String texto, String nomeCampo) {
        // Verifica se o texto da data está vázio ou nulo.
        if (texto == null || texto.trim().isEmpty()) {
            throw new RegraNegocioException(nomeCampo + " deve ser informada.");
        }
        try {
            // Analisa o texto baseando-se no formato dd/MM/yyyy HH:mm definido.
            return LocalDateTime.parse(texto.trim(), FORMATO_DATA_HORA);
        } catch (DateTimeParseException e) {
            // Lança erro caso a data esteja fora do formato esperado.
            throw new RegraNegocioException(nomeCampo + " inválida. Use o formato dd/MM/yyyy HH:mm.");
        }
    }
}
