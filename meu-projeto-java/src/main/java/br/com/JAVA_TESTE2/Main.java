package br.com.JAVA_TESTE2;

import com.exemplo.ui.BibliotecaUI;
import com.exemplo.ui.PortalUsuarioUI;
import com.exemplo.util.Util;

public class Main {

    public static void main(String[] args) {
        try {
            exibirMenuInicial();
        } catch (Exception e) {
            System.err.println("Erro fatal no sistema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void exibirMenuInicial() {
        BibliotecaUI bibliotecaUI = new BibliotecaUI();
        PortalUsuarioUI portalUsuarioUI = new PortalUsuarioUI();

        while (true) {
            Util.limparTela();
            System.out.println("=== SISTEMA DE BIBLIOTECA ===");
            System.out.println("1. Portal do Funcionário");
            System.out.println("2. Portal do Usuário");
            System.out.println("0. Encerrar");

            int opcao = Util.lerInteiro("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> bibliotecaUI.iniciar();
                case 2 -> portalUsuarioUI.iniciar();
                case 0 -> {
                    System.out.println("Até logo!");
                    return;
                }
                default -> {
                    System.out.println("Opção inválida.");
                    Util.pausar();
                }
            }
        }
    }
}