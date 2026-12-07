package studyquest.model;

import java.util.Locale;

/** Categoria de uma tarefa: define a regra de recompensa aplicada. */
public enum Categoria {
    ESTUDO("Estudo"),
    LAZER("Lazer");

    private final String valor;

    Categoria(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }

    public static Categoria deTexto(String texto) {
        if (texto == null) {
            return null;
        }
        String normalizado = texto.trim().toLowerCase(Locale.ROOT);
        for (Categoria c : values()) {
            if (c.valor.toLowerCase(Locale.ROOT).equals(normalizado)
                    || c.name().toLowerCase(Locale.ROOT).equals(normalizado)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Categoria deve ser Estudo ou Lazer.");
    }
}