package com.projetos;

import java.sql.*;

/**
 * Exercício 3 – Gerenciamento de Projetos e Tarefas
 *
 * Demonstra:
 *  - Tabelas com datas (DATE) e texto longo (TEXT)
 *  - Consulta de tarefas de um projeto com usuário responsável
 *  - Agrupamento de tarefas por status
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  Gerenciamento de Projetos e Tarefas    ");
        System.out.println("==========================================\n");

        listarTodosProjetos();
        listarTarefasDoProjeto(1);   // Redesign do Site
        listarTarefasPorStatus("EM_ANDAMENTO");

        DatabaseConnection.fecharConexao();
    }

    /**
     * Lista todos os projetos com datas de início e fim.
     */
    private static void listarTodosProjetos() {
        String sql = """
                SELECT id, nome, data_inicio, data_fim
                FROM Projetos
                ORDER BY data_inicio
                """;

        System.out.println("📋 PROJETOS CADASTRADOS:");
        System.out.println("-".repeat(70));

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.printf("  %-5s %-30s %-12s %-12s%n", "ID", "Projeto", "Início", "Fim");
            System.out.println("-".repeat(70));

            while (rs.next()) {
                String dataFim = rs.getDate("data_fim") != null
                        ? rs.getDate("data_fim").toString()
                        : "A definir";

                System.out.printf("  %-5d %-30s %-12s %-12s%n",
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getDate("data_inicio"),
                        dataFim);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar projetos: " + e.getMessage());
        }
        System.out.println();
    }

    /**
     * Lista todas as tarefas de um projeto, com responsável e status.
     * Demonstra JOIN entre Tarefas, Projetos e Usuarios.
     *
     * @param projetoId ID do projeto a consultar
     */
    private static void listarTarefasDoProjeto(int projetoId) {
        String sql = """
                SELECT
                    p.nome              AS projeto,
                    t.id                AS tarefa_id,
                    t.descricao         AS tarefa,
                    u.nome              AS responsavel,
                    t.status,
                    t.data_vencimento
                FROM Tarefas t
                    INNER JOIN Projetos p ON t.projeto_id = p.id
                    INNER JOIN Usuarios u ON t.usuario_id = u.id
                WHERE p.id = ?
                ORDER BY t.data_vencimento
                """;

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projetoId);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean primeiro = true;
                while (rs.next()) {
                    if (primeiro) {
                        System.out.printf("🗂  TAREFAS DO PROJETO: %s%n", rs.getString("projeto"));
                        System.out.println("-".repeat(75));
                        System.out.printf("  %-5s %-35s %-18s %-15s %-12s%n",
                                "ID", "Tarefa", "Responsável", "Status", "Vencimento");
                        System.out.println("-".repeat(75));
                        primeiro = false;
                    }

                    // Adiciona emoji ao status para melhor visualização
                    String statusEmoji = switch (rs.getString("status")) {
                        case "CONCLUIDA"    -> "✅ CONCLUÍDA";
                        case "EM_ANDAMENTO" -> "🔄 ANDAMENTO";
                        case "BLOQUEADA"    -> "🚫 BLOQUEADA";
                        default             -> "⏳ PENDENTE";
                    };

                    System.out.printf("  %-5d %-35s %-18s %-15s %-12s%n",
                            rs.getInt("tarefa_id"),
                            rs.getString("tarefa"),
                            rs.getString("responsavel"),
                            statusEmoji,
                            rs.getDate("data_vencimento"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar tarefas: " + e.getMessage());
        }
        System.out.println();
    }

    /**
     * Lista todas as tarefas filtradas por status.
     * Mostra quem está trabalhando em quê neste momento.
     *
     * @param status filtro de status das tarefas
     */
    private static void listarTarefasPorStatus(String status) {
        String sql = """
                SELECT
                    p.nome      AS projeto,
                    t.descricao AS tarefa,
                    u.nome      AS responsavel,
                    t.data_vencimento
                FROM Tarefas t
                    INNER JOIN Projetos p ON t.projeto_id = p.id
                    INNER JOIN Usuarios u ON t.usuario_id = u.id
                WHERE t.status = ?
                ORDER BY t.data_vencimento
                """;

        System.out.printf("🔄 TAREFAS COM STATUS '%s':%n", status);
        System.out.println("-".repeat(75));

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    System.out.printf("  [%s] %s → %s (vence: %s)%n",
                            rs.getString("projeto"),
                            rs.getString("tarefa"),
                            rs.getString("responsavel"),
                            rs.getDate("data_vencimento"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar por status: " + e.getMessage());
        }
    }
}
