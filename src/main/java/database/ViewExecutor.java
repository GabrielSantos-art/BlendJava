package database;

import database.Conexao;
import model.Participante;
import model.Participante.status;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ViewExecutor {

    public List<Participante> listarPagamentosConcluidos() {

        List<Participante> lista = new ArrayList<>();
        String sql = "SELECT * FROM pagamento_concluido";

        // ✅ Usa a classe Conexao em vez de criar conexão nova
        try (
                Connection conn = Conexao.getConexao();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                Participante p = new Participante();
                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setEmail(rs.getString("email"));
                p.setTelefone(rs.getString("telefone"));
                p.setStatus(Participante.status.valueOf(rs.getString("status_pagamento")));
                lista.add(p);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao consultar view: " + e.getMessage());
        }

        return lista;
    }
}