/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

public enum Dificuldade {
    UM(1), DOIS(2), TRES(3), QUATRO(4), CINCO(5);

    private final int valor;

    Dificuldade(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }

    public static Dificuldade deValor(int valor) {
        for (Dificuldade d : values()) {
            if (d.valor == valor) {
                return d;
            }
        }
        throw new IllegalArgumentException("Dificuldade deve estar entre 1 e 5.");
    }
}