package com.cursos;

import java.sql.*;

/**
 * Exercício 5 – Gerenciamento de Cursos e Alunos
 *
 * Demonstra:
 *  - Tabela de junção Matriculas resolvendo N:N (Alunos <-> Cursos)
 *  - Consulta 1: cursos de um aluno específico
 *  - Consulta 2: alunos de um curso específico
 *  - Relatório geral de matrículas por status
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("      Plataforma de Cursos Online        ");
        System.out.println("==========================================\n");

        listarCursosDoAluno(1);        // Rafael Andrade
        listarAlunosDoCurso(1);        // Java do Zero ao Avançado
        exibirResumoMatriculas();

        DatabaseConnection.fecharConexao();
    }

    /**
     * CONSULTA 1: Lista todos os cursos em que um aluno está matriculado.
     * Demonstra o sentido Aluno → Cursos do relacionamento N:N.
     *
     * @param alunoId ID do aluno
     */
    private static void listarCursosDoAluno(int alunoId) {
        String sql = """
                SELECT
                    a.nome          AS aluno,
                    c.titulo        AS curso,
                    c.instrutor,
                    m.data_matricula,
                    m.status
                FROM Matriculas m
                    INNER JOIN Alunos a ON m.aluno_id = a.id
                    INNER JOIN Cursos c ON m.curso_id = c.id
                WHERE a.id = ?
                ORDER BY m.data_matricula
                """;

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, alunoId);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean primeiro = true;
                int total = 0;

                while (rs.next()) {
                    if (primeiro) {
                        System.out.printf("🎓 CURSOS DO ALUNO: %s%n", rs.getString("aluno"));
                        System.out.println("-".repeat(70));
                        System.out.printf("  %-35s %-20s %-12s %-10s%n",
                                "Curso", "Instrutor", "Matrícula", "Status");
                        System.out.println("-".repeat(70));
                        primeiro = false;
                    }

                    System.out.printf("  %-35s %-20s %-12s %-10s%n",
                            rs.getString("curso"),
                            rs.getString("instrutor"),
                            rs.getDate("data_matricula"),
                            rs.getString("status"));
                    total++;
                }

                if (primeiro) {
                    System.out.println("Aluno não encontrado ou sem matrículas.");
                } else {
                    System.out.printf("%nTotal: %d curso(s) matriculado(s).%n%n", total);
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar cursos do aluno: " + e.getMessage());
        }
    }

    /**
     * CONSULTA 2: Lista todos os alunos matriculados em um curso.
     * Demonstra o sentido Curso → Alunos do relacionamento N:N.
     *
     * @param cursoId ID do curso
     */
    private static void listarAlunosDoCurso(int cursoId) {
        String sql = """
                SELECT
                    c.titulo        AS curso,
                    a.nome          AS aluno,
                    a.email,
                    m.data_matricula,
                    m.status
                FROM Matriculas m
                    INNER JOIN Cursos  c ON m.curso_id = c.id
                    INNER JOIN Alunos  a ON m.aluno_id = a.id
                WHERE c.id = ?
                ORDER BY a.nome
                """;

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cursoId);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean primeiro = true;
                int total = 0;

                while (rs.next()) {
                    if (primeiro) {
                        System.out.printf("📚 ALUNOS DO CURSO: %s%n", rs.getString("curso"));
                        System.out.println("-".repeat(75));
                        System.out.printf("  %-22s %-30s %-12s %-10s%n",
                                "Aluno", "Email", "Matrícula", "Status");
                        System.out.println("-".repeat(75));
                        primeiro = false;
                    }

                    System.out.printf("  %-22s %-30s %-12s %-10s%n",
                            rs.getString("aluno"),
                            rs.getString("email"),
                            rs.getDate("data_matricula"),
                            rs.getString("status"));
                    total++;
                }

                if (primeiro) {
                    System.out.println("Curso não encontrado ou sem alunos.");
                } else {
                    System.out.printf("%nTotal: %d aluno(s) matriculado(s).%n%n", total);
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar alunos do curso: " + e.getMessage());
        }
    }

    /**
     * Exibe um resumo geral de matrículas agrupadas por status.
     * Demonstra GROUP BY com COUNT() para relatório gerencial.
     */
    private static void exibirResumoMatriculas() {
        String sql = """
                SELECT status, COUNT(*) AS total
                FROM Matriculas
                GROUP BY status
                ORDER BY total DESC
                """;

        System.out.println("📊 RESUMO GERAL DE MATRÍCULAS:");
        System.out.println("-".repeat(35));

        try (Connection conn = DatabaseConnection.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            int totalGeral = 0;
            while (rs.next()) {
                int count = rs.getInt("total");
                totalGeral += count;
                System.out.printf("  %-12s : %3d matrícula(s)%n",
                        rs.getString("status"), count);
            }

            System.out.println("-".repeat(35));
            System.out.printf("  %-12s : %3d matrícula(s)%n", "TOTAL", totalGeral);

        } catch (SQLException e) {
            System.err.println("Erro ao exibir resumo: " + e.getMessage());
        }
    }
}
