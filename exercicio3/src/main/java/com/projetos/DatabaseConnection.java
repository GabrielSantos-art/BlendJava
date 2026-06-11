package com.projetos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Gerencia a conexão JDBC com o banco 'gerenciamento_projetos'. */
public class DatabaseConnection {

    private static final String URL     = "jdbc:mysql://localhost:3306/gerenciamento_projetos?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String SENHA   = "sua_senha";

    private static Connection conexao;

    private DatabaseConnection() {}

    public static Connection getConexao() throws SQLException {
        if (conexao == null || conexao.isClosed()) {
            conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
            System.out.println("✔ Conexão estabelecida.");
        }
        return conexao;
    }

    public static void fecharConexao() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar: " + e.getMessage());
        }
    }
}
