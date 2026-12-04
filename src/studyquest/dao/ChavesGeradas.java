package studyquest.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Apoio aos DAOs: lê o id gerado pelo AUTO_INCREMENT após um INSERT.
 */
final class ChavesGeradas {

    private ChavesGeradas() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * @param ps comando INSERT já executado com RETURN_GENERATED_KEYS
     * @return id gerado pelo banco
     * @throws SQLException se o banco não devolver a chave
     */
    static int obter(PreparedStatement ps) throws SQLException {
        try (ResultSet chaves = ps.getGeneratedKeys()) {
            if (chaves.next()) {
                return chaves.getInt(1);
            }
        }
        throw new SQLException("O banco não retornou o identificador gerado.");
    }
}
