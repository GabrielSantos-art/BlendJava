package com.biblioteca;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe utilitária responsável por gerenciar a conexão com o banco de dados.
 * Utiliza o padrão Singleton para garantir uma única instância de conexão.
 */
public class DatabaseConnection {

    // URL de conexão JDBC com o banco 'biblioteca'
    private static final String URL      = "jdbc:mysql://localhost:3306/biblioteca?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO  = "root";      // Altere conforme seu ambiente
    private static final String SENHA    = "sua_senha"; // Altere conforme seu ambiente

    private static Connection conexao;

    // Construtor privado impede instanciação externa
    private DatabaseConnection() {}

    /**
     * Retorna a conexão ativa. Cria uma nova se não existir ou estiver fechada.
     *
     * @return objeto Connection pronto para uso
     * @throws SQLException se a conexão falhar
     */
    public static Connection getConexao() throws SQLException {
        if (conexao == null || conexao.isClosed()) {
            conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
            System.out.println("✔ Conexão com o banco de dados estabelecida.");
        }
        return conexao;
    }

    /**
     * Fecha a conexão de forma segura.
     */
    public static void fecharConexao() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
                System.out.println("✔ Conexão encerrada.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }
}
