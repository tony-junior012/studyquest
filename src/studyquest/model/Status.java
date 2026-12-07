package studyquest.model;

import java.util.Locale;

/** Situação de uma tarefa; é controlada pela própria classe {@link Tarefa}. */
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