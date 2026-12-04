package studyquest.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gerencia a conexão JDBC com o MySQL usando o padrão Singleton: existe uma
 * única instância de Conexao e uma única Connection compartilhada pelos DAOs.
 *
 * <p>As credenciais NÃO ficam no código. Cada configuração é procurada, nesta
 * ordem: propriedade de sistema da JVM (-Dstudyquest.db.url ...), variável de
 * ambiente (STUDYQUEST_DB_URL ...) e o arquivo local
 * {@code config/database.properties} (ignorado pelo Git; modelo em
 * {@code config/database.properties.example}).</p>
 *
 * <p>Os DAOs fecham seus PreparedStatement/ResultSet, mas nunca esta conexão:
 * ela só é encerrada por {@link #fecharConexao()} ao sair da aplicação.</p>
 */
public final class Conexao {

    /** Caminho padrão do arquivo local de configuração (relativo à pasta do projeto). */
    public static final String ARQUIVO_CONFIGURACAO = "config/database.properties";

    private static final String URL_PADRAO =
            "jdbc:mysql://localhost:3306/studyquest?serverTimezone=America/Sao_Paulo";
    private static final String USUARIO_PADRAO = "root";

    private static Conexao instancia;
    private Connection conexao;

    // Construtor privado: impede que outras classes façam "new Conexao()".
    private Conexao() {
    }

    /**
     * Retorna a única instância de Conexao do sistema.
     */
    public static synchronized Conexao getInstancia() {
        if (instancia == null) {
            instancia = new Conexao();
        }
        return instancia;
    }

    /**
     * Devolve a conexão ativa. Se ainda não existir ou estiver fechada, abre uma nova
     * com as configurações locais.
     *
     * @throws StudyQuestException se não for possível conectar
     */
    public synchronized Connection getConexao() {
        try {
            if (conexao != null && !conexao.isClosed() && conexao.getAutoCommit() && !conexao.isValid(2)) {
                // A conexão caiu (servidor reiniciado, rede, tempo ocioso): descarta e reabre.
                // Dentro de uma transação (auto-commit desligado) não se troca a conexão:
                // a falha chega à transação, que faz rollback.
                fecharSilenciosamente();
            }
            if (conexao == null || conexao.isClosed()) {
                Properties arquivo = lerArquivoConfiguracao();
                String url = configuracao("studyquest.db.url", "STUDYQUEST_DB_URL", "db.url", arquivo, URL_PADRAO);
                String usuario = configuracao("studyquest.db.user", "STUDYQUEST_DB_USER", "db.user", arquivo, USUARIO_PADRAO);
                String senha = configuracao("studyquest.db.password", "STUDYQUEST_DB_PASSWORD", "db.password", arquivo, "");
                conexao = DriverManager.getConnection(url, usuario, senha);
            }
            return conexao;
        } catch (SQLException e) {
            // A mensagem não inclui URL nem credenciais; o detalhe técnico fica na causa.
            throw new StudyQuestException("Não foi possível conectar ao banco de dados. Verifique se o MySQL "
                    + "está em execução, se o banco 'studyquest' foi criado e se "
                    + ARQUIVO_CONFIGURACAO + " está configurado.", e);
        }
    }

    /**
     * Verifica se o banco responde, sem lançar exceção.
     *
     * @return true se a conexão estiver válida
     */
    public synchronized boolean testarConexao() {
        try {
            return getConexao().isValid(5);
        } catch (StudyQuestException | SQLException e) {
            return false;
        }
    }

    /**
     * Fecha a conexão ativa, se estiver aberta. Chamado ao encerrar a aplicação.
     */
    public synchronized void fecharConexao() {
        if (conexao != null) {
            try {
                if (!conexao.isClosed()) {
                    conexao.close();
                }
            } catch (SQLException e) {
                throw new StudyQuestException("Erro ao fechar a conexão com o banco de dados.", e);
            } finally {
                conexao = null;
            }
        }
    }

    /** Fecha a conexão quebrada sem propagar erro (ela já não responde). */
    private void fecharSilenciosamente() {
        try {
            conexao.close();
        } catch (SQLException e) {
            // Conexão já inutilizável; nada a fazer além de descartá-la.
        } finally {
            conexao = null;
        }
    }

    /** Busca um valor de configuração na ordem: JVM, ambiente, arquivo local, padrão. */
    private static String configuracao(String propriedadeSistema, String variavelAmbiente,
                                       String chaveArquivo, Properties arquivo, String padrao) {
        String valor = System.getProperty(propriedadeSistema);
        if (valor == null) {
            valor = System.getenv(variavelAmbiente);
        }
        if (valor == null) {
            valor = arquivo.getProperty(chaveArquivo);
        }
        return (valor == null) ? padrao : valor.trim();
    }

    /** Lê o arquivo local de configuração, se existir; caso contrário devolve vazio. */
    private static Properties lerArquivoConfiguracao() {
        Properties propriedades = new Properties();
        String caminho = System.getProperty("studyquest.config", ARQUIVO_CONFIGURACAO);
        Path arquivo = Paths.get(caminho);
        if (Files.isRegularFile(arquivo)) {
            try (InputStream entrada = Files.newInputStream(arquivo)) {
                propriedades.load(entrada);
            } catch (IOException e) {
                throw new StudyQuestException("Não foi possível ler o arquivo de configuração " + caminho + ".", e);
            }
        }
        return propriedades;
    }
}
