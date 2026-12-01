/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

/**
 * Representa a evidência de uma tarefa (caminho de arquivo ou URL).
 * Substitui o antigo String validado, encapsulando as regras de validação.
 */
public class Evidencia {

    private String caminhoOuUrl;

    /**
     * Cria uma evidência a partir de um caminho ou URL.
     *
     * @param caminhoOuUrl caminho/URL da evidência (não pode ser vazio)
     */
    public Evidencia(String caminhoOuUrl) {
        this.caminhoOuUrl = Validacao.exigirTextoPreenchido(caminhoOuUrl, "Evidência");
    }

    /** Altera o caminho/URL; rejeita valor vazio e mantém o anterior. */
    public void setCaminhoOuUrl(String caminhoOuUrl) {
        this.caminhoOuUrl = Validacao.exigirTextoPreenchido(caminhoOuUrl, "Evidência");
    }

    public String getCaminhoOuUrl() {
        return caminhoOuUrl;
    }

    // Aliases para compatibilidade com diferentes convenções de nome.
    public String getCaminho() {
        return caminhoOuUrl;
    }

    public String getUrl() {
        return caminhoOuUrl;
    }

    public String getPath() {
        return caminhoOuUrl;
    }

    public String getLocalizacao() {
        return caminhoOuUrl;
    }

    public String getValor() {
        return caminhoOuUrl;
    }

    @Override
    public String toString() {
        return caminhoOuUrl;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Evidencia)) {
            return false;
        }
        Evidencia other = (Evidencia) obj;
        return caminhoOuUrl.equals(other.caminhoOuUrl);
    }

    @Override
    public int hashCode() {
        return caminhoOuUrl.hashCode();
    }
}