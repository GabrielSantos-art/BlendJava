package database;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao{


    private static final String URL = "jdbc:mysql://localhost:3306/eventos_db";
    private static final String USUARIO = "root";
    private static final String SENHA = "";


    private static Connection conexaoAtiva = null;


    public static Connection getConexao() {
        try {
            if (conexaoAtiva == null || conexaoAtiva.isClosed()) {

                conexaoAtiva = DriverManager.getConnection(URL, USUARIO, SENHA);
                //System.out.println("Conexao com o banco estabelecida!");
            }
        } catch (SQLException e) {

            System.err.println("Erro ao conectar ao banco: " + e.getMessage());
        }
        return conexaoAtiva;
    }

    public static void fecharConexao() {
        try {
            // Só tenta fechar se a conexão existir e estiver aberta
            if (conexaoAtiva != null && !conexaoAtiva.isClosed()) {
                conexaoAtiva.close();
                System.out.println("Conexao encerrada.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar conexao: " + e.getMessage());
        }
    }
}