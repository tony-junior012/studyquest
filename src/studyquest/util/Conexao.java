/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package studyquest.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gerencia a conexão JDBC com o banco de dados usando o padrão Singleton.
 */
public final class Conexao {

    // Ajuste URL, usuário e senha conforme o banco escolhido pela equipe (ex.: MySQL)
    private static final String URL =
        "jdbc:mysql://localhost:3306/studyquest?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String SENHA = ""; // Tony coloque a senha do MySQL

    private static Conexao instancia;
    private Connection conexao;

    // Construtor privado: impede que outras classes façam "new Conexao()"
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
     * Devolve a conexão ativa. Se ainda não existir ou estiver fechada, abre uma nova.
     */
    public Connection getConexao() {
        try {
            if (conexao == null || conexao.isClosed()) {
                conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
            }
            return conexao;
        } catch (SQLException e) {
            throw new StudyQuestException("Não foi possível conectar ao banco de dados.", e);
        }
    }

    /**
     * Fecha a conexão ativa, se estiver aberta.
     */
    public void fecharConexao() {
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
}