package studyquest.dao;

import java.sql.SQLException;
import studyquest.util.StudyQuestException;

/**
 * Falha de acesso ao banco convertida em mensagem compreensível para o usuário.
 * O SQLException original é mantido como causa para diagnóstico.
 */
public class PersistenciaException extends StudyQuestException {

    private static final long serialVersionUID = 1L;

    // Códigos de erro do MySQL tratados com mensagem específica.
    private static final int ERRO_REGISTRO_REFERENCIADO = 1451;
    private static final int ERRO_REFERENCIA_INEXISTENTE = 1452;
    private static final int ERRO_TEXTO_LONGO = 1406;
    private static final int ERRO_RESTRICAO_CHECK = 3819;          // MySQL
    private static final int ERRO_RESTRICAO_CHECK_MARIADB = 4025;  // MariaDB (ex.: XAMPP)
    private static final String SQLSTATE_CONEXAO = "08";

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    /**
     * Converte um SQLException em PersistenciaException com mensagem amigável.
     *
     * @param acao            o que se tentava fazer (ex.: "excluir a disciplina")
     * @param mensagemVinculo mensagem usada quando o registro ainda é referenciado
     *                        por outros (exclusão bloqueada); pode ser null
     * @param erro            exceção original
     * @return exceção pronta para ser lançada
     */
    static PersistenciaException de(String acao, String mensagemVinculo, SQLException erro) {
        String mensagem;
        String estado = erro.getSQLState();
        if (erro.getErrorCode() == ERRO_REGISTRO_REFERENCIADO && mensagemVinculo != null) {
            mensagem = mensagemVinculo;
        } else if (erro.getErrorCode() == ERRO_REGISTRO_REFERENCIADO) {
            mensagem = "Não foi possível " + acao + ": existem registros vinculados.";
        } else if (erro.getErrorCode() == ERRO_REFERENCIA_INEXISTENTE) {
            mensagem = "Não foi possível " + acao + ": um registro relacionado não existe mais.";
        } else if (erro.getErrorCode() == ERRO_TEXTO_LONGO) {
            mensagem = "Não foi possível " + acao + ": um dos textos é maior que o permitido.";
        } else if (erro.getErrorCode() == ERRO_RESTRICAO_CHECK
                || erro.getErrorCode() == ERRO_RESTRICAO_CHECK_MARIADB) {
            mensagem = "Não foi possível " + acao + ": os dados violam uma regra do banco.";
        } else if (estado != null && estado.startsWith(SQLSTATE_CONEXAO)) {
            mensagem = "Não foi possível " + acao + ": a comunicação com o banco de dados falhou.";
        } else {
            mensagem = "Erro no banco de dados ao " + acao + ".";
        }
        return new PersistenciaException(mensagem, erro);
    }
}
