package com.biblioteca;

import java.sql.*;

/**
 * Exercício 1 - Sistema de Gerenciamento de Livros
 *
 * Demonstra:
 *  - Conexão JDBC com MySQL
 *  - Consulta com múltiplos JOINs (Livros + Autores + Editoras)
 *  - Listagem formatada no console
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  Sistema de Gerenciamento de Livros   ");
        System.out.println("========================================\n");

        listarTodosOsLivros();
        buscarLivrosPorAutor("Machado de Assis");

        DatabaseConnection.fecharConexao();
    }

    /**
     * Lista todos os livros do acervo, exibindo título, ano, autor e editora.
     * Demonstra o uso de INNER JOIN em três tabelas.
     */
    private static void listarTodosOsLivros() {
        // Consulta que combina Livros, Autores e Editoras via JOINs
        String sql = """
                SELECT
                    l.titulo            AS titulo,
                    l.ano_publicacao    AS ano,
                    a.nome              AS autor,
                    a.nacionalidade     AS nacionalidade,
                    e.nome              AS editora,
                    e.cidade            AS cidade
                FROM Livros l
                    INNER JOIN Autores  a ON l.autor_id   = a.id
                    INNER JOIN Editoras e ON l.editora_id = e.id
                ORDER BY l.ano_publicacao
                """;

        System.out.println("📚 ACERVO COMPLETO:");
        System.out.println("-".repeat(80));

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // Cabeçalho da tabela no console
            System.out.printf("%-40s %-6s %-25s %-20s%n",
                    "Título", "Ano", "Autor", "Editora");
            System.out.println("-".repeat(95));

            int count = 0;
            while (rs.next()) {
                System.out.printf("%-40s %-6d %-25s %-20s%n",
                        rs.getString("titulo"),
                        rs.getInt("ano"),
                        rs.getString("autor"),
                        rs.getString("editora"));
                count++;
            }

            System.out.println("-".repeat(95));
            System.out.printf("Total: %d livro(s) encontrado(s).%n%n", count);

        } catch (SQLException e) {
            System.err.println("Erro ao listar livros: " + e.getMessage());
        }
    }

    /**
     * Busca livros de um autor específico pelo nome.
     * Demonstra consulta parametrizada (PreparedStatement) para evitar SQL Injection.
     *
     * @param nomeAutor nome do autor a ser buscado
     */
    private static void buscarLivrosPorAutor(String nomeAutor) {
        String sql = """
                SELECT l.titulo, l.ano_publicacao, e.nome AS editora
                FROM Livros l
                    INNER JOIN Autores  a ON l.autor_id   = a.id
                    INNER JOIN Editoras e ON l.editora_id = e.id
                WHERE a.nome = ?
                ORDER BY l.ano_publicacao
                """;

        System.out.printf("🔍 Livros de \"%s\":%n", nomeAutor);
        System.out.println("-".repeat(60));

        // PreparedStatement protege contra SQL Injection ao usar '?'
        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomeAutor); // Substitui o '?' pelo valor real

            try (ResultSet rs = stmt.executeQuery()) {
                boolean encontrou = false;
                while (rs.next()) {
                    System.out.printf("  • %s (%d) - %s%n",
                            rs.getString("titulo"),
                            rs.getInt("ano_publicacao"),
                            rs.getString("editora"));
                    encontrou = true;
                }
                if (!encontrou) {
                    System.out.println("  Nenhum livro encontrado para este autor.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar livros por autor: " + e.getMessage());
        }

        System.out.println();
    }
}
