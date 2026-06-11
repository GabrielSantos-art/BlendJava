package com.blog;

import java.sql.*;

/**
 * Exercício 4 – Sistema de Blog Simples
 *
 * Demonstra:
 *  - Relacionamento N:N (Post <-> Categoria) via PostCategorias
 *  - LEFT JOIN para contar comentários (incluindo posts sem comentários)
 *  - GROUP BY com COUNT() para agregação
 *  - Filtro por categoria com join de 4 tabelas
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("         Sistema de Blog                 ");
        System.out.println("==========================================\n");

        listarPostsPorCategoria("Banco de Dados");
        listarPostsPorCategoria("Tecnologia");
        listarComentariosDoPost(2);

        DatabaseConnection.fecharConexao();
    }

    /**
     * Lista posts de uma categoria, com total de comentários de cada um.
     * Usa LEFT JOIN para incluir posts sem nenhum comentário (count = 0).
     * Usa GROUP BY para agregar os comentários por post.
     *
     * @param categoria nome da categoria a filtrar
     */
    private static void listarPostsPorCategoria(String categoria) {
        // LEFT JOIN em Comentarios garante que posts sem comentários apareçam com count=0
        String sql = """
                SELECT
                    p.id                AS post_id,
                    p.titulo            AS titulo,
                    p.data_publicacao   AS publicado_em,
                    COUNT(c.id)         AS total_comentarios
                FROM Posts p
                    INNER JOIN PostCategorias pc  ON p.id          = pc.post_id
                    INNER JOIN Categorias     cat ON pc.categoria_id = cat.id
                    LEFT  JOIN Comentarios    c   ON p.id          = c.post_id
                WHERE cat.nome = ?
                GROUP BY p.id, p.titulo, p.data_publicacao
                ORDER BY p.data_publicacao DESC
                """;

        System.out.printf("📰 POSTS DA CATEGORIA '%s':%n", categoria);
        System.out.println("-".repeat(75));

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categoria);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean encontrou = false;
                while (rs.next()) {
                    encontrou = true;
                    int comentarios = rs.getInt("total_comentarios");
                    String comentariosLabel = comentarios == 1
                            ? "1 comentário"
                            : comentarios + " comentários";

                    System.out.printf("  [#%d] %s%n", rs.getInt("post_id"), rs.getString("titulo"));
                    System.out.printf("       📅 %s | 💬 %s%n",
                            rs.getTimestamp("publicado_em").toLocalDateTime().toLocalDate(),
                            comentariosLabel);
                    System.out.println();
                }
                if (!encontrou) {
                    System.out.println("  Nenhum post encontrado nesta categoria.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar posts: " + e.getMessage());
        }
    }

    /**
     * Lista todos os comentários de um post específico.
     *
     * @param postId ID do post
     */
    private static void listarComentariosDoPost(int postId) {
        String sql = """
                SELECT p.titulo, c.autor, c.conteudo, c.data_comentario
                FROM Comentarios c
                    INNER JOIN Posts p ON c.post_id = p.id
                WHERE c.post_id = ?
                ORDER BY c.data_comentario
                """;

        System.out.printf("💬 COMENTÁRIOS DO POST #%d:%n", postId);
        System.out.println("-".repeat(65));

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, postId);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean primeiro = true;
                while (rs.next()) {
                    if (primeiro) {
                        System.out.printf("  Post: \"%s\"%n%n", rs.getString("titulo"));
                        primeiro = false;
                    }
                    System.out.printf("  👤 %s (%s):%n",
                            rs.getString("autor"),
                            rs.getTimestamp("data_comentario").toLocalDateTime().toLocalDate());
                    System.out.printf("     \"%s\"%n%n", rs.getString("conteudo"));
                }
                if (primeiro) {
                    System.out.println("  Nenhum comentário encontrado.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar comentários: " + e.getMessage());
        }
    }
}
