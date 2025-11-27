package com.exemplo.ui;

import com.exemplo.model.Usuario;
import com.exemplo.model.dto.ResumoCompraUsuario;
import com.exemplo.model.dto.ResumoEmprestimoUsuario;
import com.exemplo.service.PortalUsuarioService;
import com.exemplo.util.Util;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PortalUsuarioUI {

    private static final DateTimeFormatter DATA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PortalUsuarioService portalService;
    private Usuario usuarioLogado;

    public PortalUsuarioUI() {
        this.portalService = new PortalUsuarioService();
    }

    public void iniciar() {
        while (true) {
            Util.limparTela();
            System.out.println("=== PORTAL DO USUÁRIO ===");
            System.out.println("1. Fazer login");
            System.out.println("2. Criar novo cadastro");
            System.out.println("0. Voltar");

            int opcao = Util.lerInteiro("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> fazerLogin();
                case 2 -> cadastrarNovoUsuario();
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Opção inválida!");
                    Util.pausar();
                }
            }
        }
    }

    private void fazerLogin() {
        Util.limparTela();
        System.out.println("=== LOGIN DO USUÁRIO ===");

        String login = Util.lerString("Email ou CPF: ");
        String senha = Util.lerString("Senha: ");

        try {
            usuarioLogado = portalService.autenticar(login, senha);
            System.out.println("\nBem-vindo(a), " + usuarioLogado.getNome() + "!");
            Util.pausar();
            menuUsuarioLogado();
        } catch (IllegalArgumentException e) {
            System.out.println("Atenção: " + e.getMessage());
            Util.pausar();
        } catch (RuntimeException e) {
            System.out.println("Erro inesperado ao efetuar login.");
            System.out.println(e.getMessage());
            Util.pausar();
        }
    }

    private void cadastrarNovoUsuario() {
        Util.limparTela();
        System.out.println("=== CADASTRO DE NOVO USUÁRIO ===");

        String nome = Util.lerString("Nome completo: ");
        String email = Util.lerString("Email: ");
        String cpf = Util.lerString("CPF (000.000.000-00): ");
        String telefone = Util.lerString("Telefone ((00) 90000-0000): ");
        String senha = Util.lerString("Senha (mín. 6 caracteres): ");

        try {
            Usuario usuario = portalService.registrarUsuario(nome, email, cpf, telefone, senha);
            System.out.println("\nCadastro concluído! Use seu email ou CPF para fazer login.");
            System.out.println("Usuário: " + usuario.getNome());
        } catch (IllegalArgumentException e) {
            System.out.println("Não foi possível concluir o cadastro: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Erro inesperado ao cadastrar usuário.");
            System.out.println(e.getMessage());
        }
        Util.pausar();
    }

    private void menuUsuarioLogado() {
        while (usuarioLogado != null) {
            Util.limparTela();
            System.out.println("=== MEU PAINEL ===");
            System.out.println("Usuário: " + usuarioLogado.getNome());
            System.out.println("Email : " + usuarioLogado.getEmail());
            System.out.println();
            System.out.println("1. Visualizar meus empréstimos e multas");
            System.out.println("2. Visualizar meus livros comprados");
            System.out.println("0. Fazer logout");

            int opcao = Util.lerInteiro("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> mostrarEmprestimos();
                case 2 -> mostrarCompras();
                case 0 -> {
                    usuarioLogado = null;
                    System.out.println("Logout realizado com sucesso!");
                    Util.pausar();
                }
                default -> {
                    System.out.println("Opção inválida!");
                    Util.pausar();
                }
            }
        }
    }

    private void mostrarEmprestimos() {
        Util.limparTela();
        System.out.println("=== MEUS EMPRÉSTIMOS ===");

        List<ResumoEmprestimoUsuario> resumos = portalService.consultarEmprestimos(usuarioLogado.getId());

        if (resumos.isEmpty()) {
            System.out.println("Você não possui empréstimos registrados.");
        } else {
            System.out.printf("%-35s %-12s %-12s %-10s %-12s %-10s%n",
                    "Título", "Empréstimo", "Devolução", "Status", "Dias atraso", "Multa");
            System.out.println("-".repeat(100));

            for (ResumoEmprestimoUsuario resumo : resumos) {
                System.out.printf("%-35.35s %-12s %-12s %-10s %-12d R$ %-9.2f%n",
                        resumo.tituloLivro(),
                        formatarData(resumo.dataEmprestimo()),
                        formatarData(resumo.dataPrevistaDevolucao()),
                        resumo.status(),
                        resumo.diasAtraso(),
                        resumo.valorMulta().doubleValue());
            }

            BigDecimal totalMultas = portalService.calcularTotalMultas(resumos);
            System.out.println("\nTotal em multas abertas: R$ " + totalMultas);
        }
        Util.pausar();
    }

    private void mostrarCompras() {
        Util.limparTela();
        System.out.println("=== MEUS LIVROS COMPRADOS ===");

        List<ResumoCompraUsuario> compras = portalService.consultarCompras(usuarioLogado.getId());

        if (compras.isEmpty()) {
            System.out.println("Nenhuma compra registrada para este usuário.");
        } else {
            System.out.printf("%-40s %-12s %-10s %-10s%n", "Título", "Data", "Valor", "Status");
            System.out.println("-".repeat(85));
            BigDecimal total = BigDecimal.ZERO;

            for (ResumoCompraUsuario compra : compras) {
                System.out.printf("%-40.40s %-12s R$ %-8.2f %-10s%n",
                        compra.tituloLivro(),
                        formatarData(compra.dataCompra()),
                        compra.valor().doubleValue(),
                        compra.status());
                total = total.add(compra.valor());
            }

            System.out.printf("\nTotal investido em compras: R$ %.2f%n", total.doubleValue());
        }
        Util.pausar();
    }

    private String formatarData(java.time.LocalDate data) {
        return data == null ? "-" : DATA_FORMATTER.format(data);
    }
}




