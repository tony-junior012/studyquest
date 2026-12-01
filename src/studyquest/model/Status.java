/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

import java.util.Locale;

public enum Status {
    PENDENTE("Pendente"),
    ATRASADA("Atrasada"),
    CONCLUIDA("Concluída");

    private final String valor;

    Status(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }

    public static Status deTexto(String texto) {
        if (texto == null) {
            return null;
        }
        String normalizado = texto.trim().toLowerCase(Locale.ROOT);
        for (Status s : values()) {
            if (s.valor.toLowerCase(Locale.ROOT).equals(normalizado)
                    || s.name().toLowerCase(Locale.ROOT).equals(normalizado)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Status desconhecido: " + texto);
    }
}