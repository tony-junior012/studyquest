package studyquest.controller.repositorio;

import java.util.function.Supplier;

/**
 * Contrato para executar várias operações de repositório como uma única
 * unidade: ou todas são gravadas, ou nenhuma (rollback). Permite que os
 * controllers usem transações sem conhecer JDBC.
 */
public interface GerenciadorTransacao {

    /**
     * Executa a operação dentro de uma transação. Se já houver uma transação
     * em andamento, a operação participa dela.
     *
     * @param operacao trabalho a executar
     * @param <T>      tipo do resultado
     * @return resultado da operação, após o commit
     */
    <T> T executar(Supplier<T> operacao);
}
