package com.loja;

import java.math.BigDecimal;
import java.sql.*;

/**
 * Exercício 2 – Registro de Pedidos Online
 *
 * Demonstra:
 *  - Relacionamento Muitos-para-Muitos via tabela ItensPedido
 *  - Consulta de pedidos de um cliente específico com JOIN de 4 tabelas
 *  - Inserção de novo pedido dentro de uma transação
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("    Sistema de Pedidos Online            ");
        System.out.println("==========================================\n");

        listarPedidosDoCliente(1); // Exibe pedidos da Ana Souza (id=1)
        exibirResumoEstoque();

        DatabaseConnection.fecharConexao();
    }

    /**
     * Lista todos os pedidos de um cliente, com produtos e quantidades.
     * Demonstra JOIN entre Clientes, Pedidos, ItensPedido e Produtos.
     *
     * @param clienteId ID do cliente a consultar
     */
    private static void listarPedidosDoCliente(int clienteId) {
        String sql = """
                SELECT
                    c.nome                              AS cliente,
                    p.id                                AS pedido_id,
                    p.data_pedido,
                    p.status,
                    pr.nome                             AS produto,
                    ip.quantidade,
                    ip.preco_unitario,
                    (ip.quantidade * ip.preco_unitario) AS subtotal
                FROM Clientes c
                    INNER JOIN Pedidos     p  ON c.id          = p.cliente_id
                    INNER JOIN ItensPedido ip ON p.id          = ip.pedido_id
                    INNER JOIN Produtos    pr ON ip.produto_id = pr.id
                WHERE c.id = ?
                ORDER BY p.id, pr.nome
                """;

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);

            try (ResultSet rs = stmt.executeQuery()) {
                int pedidoAtual = -1;
                BigDecimal totalPedido = BigDecimal.ZERO;
                String clienteNome = "";

                System.out.printf("📦 PEDIDOS DO CLIENTE ID %d:%n", clienteId);
                System.out.println("=".repeat(70));

                while (rs.next()) {
                    int pedidoId = rs.getInt("pedido_id");
                    clienteNome = rs.getString("cliente");

                    // Detecta quando muda de pedido e imprime subtotal anterior
                    if (pedidoId != pedidoAtual) {
                        if (pedidoAtual != -1) {
                            System.out.printf("  %-45s R$ %8.2f%n", "TOTAL DO PEDIDO:", totalPedido);
                            System.out.println("-".repeat(70));
                        }
                        System.out.printf("%nCliente : %s%n", clienteNome);
                        System.out.printf("Pedido  : #%d | Data: %s | Status: %s%n",
                                pedidoId,
                                rs.getTimestamp("data_pedido").toLocalDateTime().toLocalDate(),
                                rs.getString("status"));
                        System.out.println("-".repeat(70));
                        System.out.printf("  %-35s %5s  %10s  %10s%n",
                                "Produto", "Qtd", "Preço Unit.", "Subtotal");
                        System.out.println("-".repeat(70));

                        pedidoAtual = pedidoId;
                        totalPedido = BigDecimal.ZERO;
                    }

                    BigDecimal subtotal = rs.getBigDecimal("subtotal");
                    totalPedido = totalPedido.add(subtotal);

                    System.out.printf("  %-35s %5d  R$%8.2f  R$%8.2f%n",
                            rs.getString("produto"),
                            rs.getInt("quantidade"),
                            rs.getBigDecimal("preco_unitario"),
                            subtotal);
                }

                // Imprime total do último pedido
                if (pedidoAtual != -1) {
                    System.out.printf("  %-45s R$ %8.2f%n", "TOTAL DO PEDIDO:", totalPedido);
                    System.out.println("=".repeat(70));
                } else {
                    System.out.println("Nenhum pedido encontrado para este cliente.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar pedidos: " + e.getMessage());
        }
        System.out.println();
    }

    /**
     * Exibe um resumo do estoque atual de todos os produtos.
     */
    private static void exibirResumoEstoque() {
        String sql = "SELECT nome, preco, estoque FROM Produtos ORDER BY nome";

        System.out.println("\n🏪 ESTOQUE ATUAL:");
        System.out.println("-".repeat(55));
        System.out.printf("  %-30s  %10s  %6s%n", "Produto", "Preço", "Estoque");
        System.out.println("-".repeat(55));

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                System.out.printf("  %-30s  R$%8.2f  %6d%n",
                        rs.getString("nome"),
                        rs.getBigDecimal("preco"),
                        rs.getInt("estoque"));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar estoque: " + e.getMessage());
        }
        System.out.println("-".repeat(55));
    }
}
