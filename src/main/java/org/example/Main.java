package org.example;

import model.Participante;
import java.util.List;
import java.util.Scanner;
import database.ViewExecutor;

public class Main {
    static void main(String[] args) {

        Scanner log = new Scanner(System.in);
        ViewExecutor viewExecutor = new ViewExecutor();
        int op;

        do {
            System.out.println("--MENU EVENTO--");
            System.out.println("[1] - Listar candidatos confirmados");
            op = log.nextInt();

            switch (op) {
                case 1:
                    List<Participante> lista = viewExecutor.listarPagamentosConcluidos();

                    if (lista.isEmpty()) {
                        System.out.println("Nenhum pagamento concluido encontrado.");
                    } else {
                        for (Participante p : lista) {
                            System.out.println("Nome: " + p.getNome());
                            System.out.println("Email: " + p.getEmail());
                            System.out.println("Status: " + p.getStatus());
                            System.out.println("----------");
                        }
                    }
                    break;
            }
        } while (op != 0);
    }
}
