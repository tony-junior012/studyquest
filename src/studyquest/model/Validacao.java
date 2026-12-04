/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

/**
 * Apoio às classes de domínio: reúne as verificações simples que se repetem
 * (texto preenchido, valor não negativo, positivo, faixa e objeto não nulo),
 * evitando duplicar a mesma lógica em cada classe. Não representa uma entidade
 * do sistema e é visível apenas dentro do pacote.
 */
final class Validacao {

    private Validacao() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * Garante que o texto não seja nulo nem vazio.
     *
     * @param valor     texto recebido
     * @param nomeCampo nome do campo, usado na mensagem de erro
     * @return o texto sem espaços nas pontas
     */
    static String exigirTextoPreenchido(String valor, String nomeCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " não pode ser vazio.");
        }
        return valor.trim();
    }

    /** Garante valor maior ou igual a zero. */
    static int exigirNaoNegativo(int valor, String nomeCampo) {
        if (valor < 0) {
            throw new IllegalArgumentException(nomeCampo + " não pode ser negativo.");
        }
        return valor;
    }

    /** Garante valor maior que zero. */
    static int exigirPositivo(int valor, String nomeCampo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(nomeCampo + " deve ser maior que zero.");
        }
        return valor;
    }

    /** Garante valor dentro da faixa [minimo, maximo], inclusive. */
    static int exigirNaFaixa(int valor, int minimo, int maximo, String nomeCampo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(
                    nomeCampo + " deve estar entre " + minimo + " e " + maximo + ".");
        }
        return valor;
    }

    /**
     * Garante que o identificador gerado pelo banco seja positivo e que não
     * substitua outro já atribuído (o id de um registro não muda).
     *
     * @param atual id atual do objeto (null se ainda não gravado)
     * @param novo  id a atribuir
     * @return o novo id validado
     */
    static Integer exigirIdUnico(Integer atual, int novo) {
        exigirPositivo(novo, "Identificador");
        if (atual != null && atual != novo) {
            throw new IllegalStateException("O identificador já foi definido e não pode ser alterado.");
        }
        return novo;
    }

    /** Garante que o objeto informado não seja nulo. */
    static void exigirNaoNulo(Object valor, String nomeCampo) {
        if (valor == null) {
            throw new IllegalArgumentException(nomeCampo + " é obrigatório.");
        }
    }
}
