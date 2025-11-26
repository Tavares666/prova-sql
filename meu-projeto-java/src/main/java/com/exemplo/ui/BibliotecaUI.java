package com.exemplo.ui;

import com.exemplo.model.*;
import com.exemplo.service.BibliotecaService;
import com.exemplo.util.DatabaseConnection;
import com.exemplo.util.DatabaseSetup;
import com.exemplo.util.Util;

import java.util.List;
import java.util.Map;

public class BibliotecaUI {
    private final BibliotecaService service;

    public BibliotecaUI() {
        this.service = new BibliotecaService();
    }

    public void iniciar() {
        System.out.println("=== SISTEMA DE GERENCIAMENTO DE BIBLIOTECA ===");

        try {
            // Configurar banco de dados automaticamente
            System.out.println("Verificando configuração do banco de dados...");
            DatabaseSetup.setupDatabase();

            if (!fazerLogin()) {
                System.out.println("Login falhou. Encerrando sistema.");
                return;
            }

            mostrarMenuPrincipal();

        } catch (Exception e) {
            System.out.println("ERRO: Falha na inicialização do sistema!");
            System.out.println("Detalhes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean fazerLogin() {
        System.out.println("\n=== LOGIN ===");

        int tentativas = 3;
        while (tentativas > 0) {
            String login = Util.lerString("Login: ");
            String senha = Util.lerString("Senha: ");

            if (service.fazerLogin(login, senha)) {
                System.out.println("Login realizado com sucesso! Bem-vindo, " + service.getFuncionarioLogado().getNome());
                return true;
            } else {
                tentativas--;
                System.out.println("Login ou senha incorretos. Tentativas restantes: " + tentativas);
            }
        }
        return false;
    }

    private void mostrarMenuPrincipal() {
        while (true) {
            Util.limparTela();
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("Funcionário logado: " + service.getFuncionarioLogado().getNome());
            System.out.println("Cargo: " + service.getFuncionarioLogado().getCargo());
            System.out.println();
            System.out.println("1. Gerenciar Livros");
            System.out.println("2. Gerenciar Usuários");
            System.out.println("3. Gerenciar Empréstimos");
            System.out.println("4. Relatórios");
            System.out.println("5. Gerenciar Funcionários");
            System.out.println("0. Sair");
            System.out.println();

            int opcao = Util.lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1:
                    menuLivros();
                    break;
                case 2:
                    menuUsuarios();
                    break;
                case 3:
                    menuEmprestimos();
                    break;
                case 4:
                    menuRelatorios();
                    break;
                case 5:
                    menuFuncionarios();
                    break;
                case 0:
                    System.out.println("Encerrando sistema...");
                    service.fazerLogout();
                    DatabaseConnection.closeConnection();
                    return;
                default:
                    System.out.println("Opção inválida!");
                    Util.pausar();
            }
        }
    }

    private void menuLivros() {
        while (true) {
            Util.limparTela();
            System.out.println("\n=== GERENCIAMENTO DE LIVROS ===");
            System.out.println("1. Cadastrar Livro");
            System.out.println("2. Listar Livros");
            System.out.println("3. Buscar Livro por Título");
            System.out.println("4. Listar Livros Disponíveis");
            System.out.println("5. Atualizar Livro");
            System.out.println("6. Excluir Livro");
            System.out.println("0. Voltar");
            System.out.println();

            int opcao = Util.lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1:
                    cadastrarLivro();
                    break;
                case 2:
                    listarLivros();
                    break;
                case 3:
                    buscarLivroPorTitulo();
                    break;
                case 4:
                    listarLivrosDisponiveis();
                    break;
                case 5:
                    atualizarLivro();
                    break;
                case 6:
                    excluirLivro();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Opção inválida!");
                    Util.pausar();
            }
        }
    }

    private void cadastrarLivro() {
        Util.limparTela();
        System.out.println("\n=== CADASTRAR LIVRO ===");

        String titulo = Util.lerString("Título: ");
        String autor = Util.lerString("Autor: ");
        String editora = Util.lerString("Editora: ");
        String genero = Util.lerString("Gênero: ");
        int ano = Util.lerInteiro("Ano: ");
        String isbn = Util.lerString("ISBN: ");
        int quantidade = Util.lerInteiro("Quantidade disponível: ");

        if (service.cadastrarLivro(titulo, autor, editora, genero, ano, isbn, quantidade)) {
            System.out.println("Livro cadastrado com sucesso!");
        } else {
            System.out.println("Erro ao cadastrar livro.");
        }
        Util.pausar();
    }

    private void listarLivros() {
        Util.limparTela();
        System.out.println("\n=== LISTA DE LIVROS ===");

        List<Livro> livros = service.listarLivros();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
        } else {
            System.out.printf("%-5s %-30s %-20s %-15s %-10s %-15s %-5s%n",
                    "ID", "Título", "Autor", "Editora", "Ano", "ISBN", "Qtd");
            System.out.println("-".repeat(110));

            for (Livro livro : livros) {
                System.out.printf("%-5d %-30.30s %-20.20s %-15.15s %-10d %-15.15s %-5d%n",
                        livro.getId(),
                        livro.getTitulo(),
                        livro.getAutor(),
                        livro.getEditora() != null ? livro.getEditora() : "",
                        livro.getAno(),
                        livro.getIsbn(),
                        livro.getQuantidadeDisponivel());
            }
        }
        Util.pausar();
    }

    private void buscarLivroPorTitulo() {
        Util.limparTela();
        System.out.println("\n=== BUSCAR LIVRO POR TÍTULO ===");

        String titulo = Util.lerString("Digite o título (ou parte dele): ");

        List<Livro> livros = service.buscarLivrosPorTitulo(titulo);
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado com esse título.");
        } else {
            System.out.printf("%-5s %-30s %-20s %-15s %-10s %-15s %-5s%n",
                    "ID", "Título", "Autor", "Editora", "Ano", "ISBN", "Qtd");
            System.out.println("-".repeat(110));

            for (Livro livro : livros) {
                System.out.printf("%-5d %-30.30s %-20.20s %-15.15s %-10d %-15.15s %-5d%n",
                        livro.getId(),
                        livro.getTitulo(),
                        livro.getAutor(),
                        livro.getEditora() != null ? livro.getEditora() : "",
                        livro.getAno(),
                        livro.getIsbn(),
                        livro.getQuantidadeDisponivel());
            }
        }
        Util.pausar();
    }

    private void listarLivrosDisponiveis() {
        Util.limparTela();
        System.out.println("\n=== LIVROS DISPONÍVEIS PARA EMPRÉSTIMO ===");

        List<Livro> livros = service.listarLivrosDisponiveis();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro disponível no momento.");
        } else {
            System.out.printf("%-5s %-30s %-20s %-15s %-10s %-15s %-5s%n",
                    "ID", "Título", "Autor", "Editora", "Ano", "ISBN", "Qtd");
            System.out.println("-".repeat(110));

            for (Livro livro : livros) {
                System.out.printf("%-5d %-30.30s %-20.20s %-15.15s %-10d %-15.15s %-5d%n",
                        livro.getId(),
                        livro.getTitulo(),
                        livro.getAutor(),
                        livro.getEditora() != null ? livro.getEditora() : "",
                        livro.getAno(),
                        livro.getIsbn(),
                        livro.getQuantidadeDisponivel());
            }
        }
        Util.pausar();
    }

    private void atualizarLivro() {
        Util.limparTela();
        System.out.println("\n=== ATUALIZAR LIVRO ===");

        int id = Util.lerInteiro("Digite o ID do livro: ");
        Livro livro = service.buscarLivroPorId(id);

        if (livro == null) {
            System.out.println("Livro não encontrado!");
            Util.pausar();
            return;
        }

        System.out.println("Dados atuais:");
        System.out.println("Título: " + livro.getTitulo());
        System.out.println("Autor: " + livro.getAutor());
        System.out.println("Editora: " + (livro.getEditora() != null ? livro.getEditora() : "N/A"));
        System.out.println("Gênero: " + (livro.getGenero() != null ? livro.getGenero() : "N/A"));
        System.out.println("Ano: " + livro.getAno());
        System.out.println("ISBN: " + livro.getIsbn());
        System.out.println("Quantidade: " + livro.getQuantidadeDisponivel());
        System.out.println();

        String titulo = Util.lerString("Novo título (ou Enter para manter): ");
        if (titulo.trim().isEmpty()) titulo = livro.getTitulo();

        String autor = Util.lerString("Novo autor (ou Enter para manter): ");
        if (autor.trim().isEmpty()) autor = livro.getAutor();

        String editora = Util.lerString("Nova editora (ou Enter para manter): ");
        if (editora.trim().isEmpty()) editora = livro.getEditora();

        String genero = Util.lerString("Novo gênero (ou Enter para manter): ");
        if (genero.trim().isEmpty()) genero = livro.getGenero();

        String anoStr = Util.lerString("Novo ano (ou Enter para manter): ");
        int ano = anoStr.trim().isEmpty() ? livro.getAno() : Integer.parseInt(anoStr);

        String isbn = Util.lerString("Novo ISBN (ou Enter para manter): ");
        if (isbn.trim().isEmpty()) isbn = livro.getIsbn();

        String qtdStr = Util.lerString("Nova quantidade (ou Enter para manter): ");
        int quantidade = qtdStr.trim().isEmpty() ? livro.getQuantidadeDisponivel() : Integer.parseInt(qtdStr);

        if (service.atualizarLivro(id, titulo, autor, editora, genero, ano, isbn, quantidade)) {
            System.out.println("Livro atualizado com sucesso!");
        } else {
            System.out.println("Erro ao atualizar livro.");
        }
        Util.pausar();
    }

    private void excluirLivro() {
        Util.limparTela();
        System.out.println("\n=== EXCLUIR LIVRO ===");

        int id = Util.lerInteiro("Digite o ID do livro: ");
        Livro livro = service.buscarLivroPorId(id);

        if (livro == null) {
            System.out.println("Livro não encontrado!");
            Util.pausar();
            return;
        }

        System.out.println("Dados do livro:");
        System.out.println("Título: " + livro.getTitulo());
        System.out.println("Autor: " + livro.getAutor());
        System.out.println();

        String confirmacao = Util.lerString("Tem certeza que deseja excluir este livro? (S/N): ");
        if (confirmacao.equalsIgnoreCase("S")) {
            if (service.excluirLivro(id)) {
                System.out.println("Livro excluído com sucesso!");
            } else {
                System.out.println("Erro ao excluir livro.");
            }
        } else {
            System.out.println("Operação cancelada.");
        }
        Util.pausar();
    }

    // Menus para usuários e empréstimos seguiriam o mesmo padrão...
    // Por brevidade, vou implementar apenas os básicos

    private void menuUsuarios() {
        while (true) {
            Util.limparTela();
            System.out.println("\n=== GERENCIAMENTO DE USUÁRIOS ===");
            System.out.println("1. Cadastrar Usuário");
            System.out.println("2. Listar Usuários");
            System.out.println("3. Buscar Usuário por Nome");
            System.out.println("4. Atualizar Usuário");
            System.out.println("5. Excluir Usuário");
            System.out.println("0. Voltar");
            System.out.println();

            int opcao = Util.lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrarUsuario();
                case 2 -> listarUsuarios();
                case 3 -> buscarUsuariosPorNome();
                case 4 -> atualizarUsuario();
                case 5 -> excluirUsuario();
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

    private void cadastrarUsuario() {
        Util.limparTela();
        System.out.println("\n=== CADASTRAR USUÁRIO ===");

        String nome = Util.lerString("Nome: ");
        String email = Util.lerString("Email: ");
        String cpf = Util.lerString("CPF (000.000.000-00): ");
        String telefone = Util.lerString("Telefone: ");

        if (service.cadastrarUsuario(nome, email, cpf, telefone)) {
            System.out.println("Usuário cadastrado com sucesso!");
        } else {
            System.out.println("Falha ao cadastrar usuário.");
        }
        Util.pausar();
    }

    private void listarUsuarios() {
        Util.limparTela();
        System.out.println("\n=== LISTA DE USUÁRIOS ===");

        List<Usuario> usuarios = service.listarUsuarios();
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            Util.pausar();
            return;
        }

        System.out.printf("%-5s %-25s %-25s %-16s %-15s%n",
                "ID", "Nome", "Email", "CPF", "Telefone");
        System.out.println("-".repeat(95));

        for (Usuario usuario : usuarios) {
            System.out.printf("%-5d %-25.25s %-25.25s %-16s %-15.15s%n",
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getEmail(),
                    usuario.getCpf(),
                    usuario.getTelefone() != null ? usuario.getTelefone() : "");
        }
        Util.pausar();
    }

    private void buscarUsuariosPorNome() {
        Util.limparTela();
        System.out.println("\n=== BUSCAR USUÁRIO POR NOME ===");
        String termo = Util.lerString("Digite o nome (ou parte): ");

        List<Usuario> usuarios = service.buscarUsuariosPorNome(termo);
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário encontrado.");
        } else {
            System.out.printf("%-5s %-25s %-25s %-16s %-15s%n",
                    "ID", "Nome", "Email", "CPF", "Telefone");
            System.out.println("-".repeat(95));
            for (Usuario usuario : usuarios) {
                System.out.printf("%-5d %-25.25s %-25.25s %-16s %-15.15s%n",
                        usuario.getId(),
                        usuario.getNome(),
                        usuario.getEmail(),
                        usuario.getCpf(),
                        usuario.getTelefone() != null ? usuario.getTelefone() : "");
            }
        }
        Util.pausar();
    }

    private void atualizarUsuario() {
        Util.limparTela();
        System.out.println("\n=== ATUALIZAR USUÁRIO ===");

        int id = Util.lerInteiro("Digite o ID do usuário: ");
        Usuario usuario = service.buscarUsuarioPorId(id);

        if (usuario == null) {
            System.out.println("Usuário não encontrado.");
            Util.pausar();
            return;
        }

        System.out.println("Nome atual: " + usuario.getNome());
        String nome = Util.lerString("Novo nome (Enter para manter): ");
        if (nome.isBlank()) nome = usuario.getNome();

        System.out.println("Email atual: " + usuario.getEmail());
        String email = Util.lerString("Novo email (Enter para manter): ");
        if (email.isBlank()) email = usuario.getEmail();

        System.out.println("CPF atual: " + usuario.getCpf());
        String cpf = Util.lerString("Novo CPF (Enter para manter): ");
        if (cpf.isBlank()) cpf = usuario.getCpf();

        System.out.println("Telefone atual: " + (usuario.getTelefone() != null ? usuario.getTelefone() : "N/A"));
        String telefone = Util.lerString("Novo telefone (Enter para manter): ");
        if (telefone.isBlank()) telefone = usuario.getTelefone();

        if (service.atualizarUsuario(id, nome, email, cpf, telefone)) {
            System.out.println("Usuário atualizado com sucesso!");
        } else {
            System.out.println("Falha ao atualizar usuário.");
        }
        Util.pausar();
    }

    private void excluirUsuario() {
        Util.limparTela();
        System.out.println("\n=== EXCLUIR USUÁRIO ===");

        int id = Util.lerInteiro("Digite o ID do usuário: ");
        Usuario usuario = service.buscarUsuarioPorId(id);

        if (usuario == null) {
            System.out.println("Usuário não encontrado.");
            Util.pausar();
            return;
        }

        System.out.println("Usuário: " + usuario.getNome() + " (" + usuario.getEmail() + ")");
        String confirmacao = Util.lerString("Confirma exclusão? (S/N): ");
        if (confirmacao.equalsIgnoreCase("S")) {
            if (service.excluirUsuario(id)) {
                System.out.println("Usuário excluído com sucesso!");
            } else {
                System.out.println("Não foi possível excluir o usuário.");
            }
        } else {
            System.out.println("Operação cancelada.");
        }
        Util.pausar();
    }

    private void menuEmprestimos() {
        while (true) {
            Util.limparTela();
            System.out.println("\n=== GERENCIAMENTO DE EMPRÉSTIMOS ===");
            System.out.println("1. Registrar Empréstimo");
            System.out.println("2. Registrar Devolução");
            System.out.println("3. Listar Todos os Empréstimos");
            System.out.println("4. Listar Empréstimos Pendentes");
            System.out.println("5. Listar Empréstimos Vencidos");
            System.out.println("6. Histórico por Usuário");
            System.out.println("0. Voltar");
            System.out.println();

            int opcao = Util.lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> registrarEmprestimo();
                case 2 -> registrarDevolucao();
                case 3 -> listarEmprestimos();
                case 4 -> listarEmprestimosPendentes();
                case 5 -> listarEmprestimosVencidos();
                case 6 -> mostrarHistoricoEmprestimosUsuario();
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

    private void registrarEmprestimo() {
        Util.limparTela();
        System.out.println("\n=== REGISTRAR EMPRÉSTIMO ===");

        int idLivro = Util.lerInteiro("ID do Livro: ");
        int idUsuario = Util.lerInteiro("ID do Usuário: ");

        String resultado = service.registrarEmprestimo(idLivro, idUsuario);
        System.out.println(resultado);
        Util.pausar();
    }

    private void registrarDevolucao() {
        Util.limparTela();
        System.out.println("\n=== REGISTRAR DEVOLUÇÃO ===");

        int idLivro = Util.lerInteiro("ID do Livro: ");
        int idUsuario = Util.lerInteiro("ID do Usuário: ");

        String resultado = service.registrarDevolucao(idLivro, idUsuario);
        System.out.println(resultado);
        Util.pausar();
    }

    private void listarEmprestimos() {
        Util.limparTela();
        System.out.println("\n=== LISTA DE EMPRÉSTIMOS ===");

        List<Emprestimo> emprestimos = service.listarEmprestimos();
        if (emprestimos.isEmpty()) {
            System.out.println("Nenhum empréstimo registrado.");
        } else {
            imprimirTabelaEmprestimos(emprestimos);
        }
        Util.pausar();
    }

    private void listarEmprestimosPendentes() {
        Util.limparTela();
        System.out.println("\n=== EMPRÉSTIMOS PENDENTES ===");

        List<Emprestimo> emprestimos = service.listarEmprestimosPendentes();
        if (emprestimos.isEmpty()) {
            System.out.println("Nenhum empréstimo pendente no momento.");
        } else {
            imprimirTabelaEmprestimos(emprestimos);
        }
        Util.pausar();
    }

    private void listarEmprestimosVencidos() {
        Util.limparTela();
        System.out.println("\n=== EMPRÉSTIMOS VENCIDOS ===");

        List<Map<String, Object>> vencidos = service.listarEmprestimosVencidos();
        if (vencidos.isEmpty()) {
            System.out.println("Nenhum empréstimo vencido.");
        } else {
            System.out.printf("%-5s %-30s %-25s %-12s %-12s %-6s%n",
                    "ID", "Livro", "Usuário", "Devolução", "Dias atraso", "Status");
            System.out.println("-".repeat(100));

            for (Map<String, Object> item : vencidos) {
                System.out.printf("%-5d %-30.30s %-25.25s %-12s %-12d %-6s%n",
                        item.get("id_emprestimo"),
                        item.get("titulo_livro"),
                        item.get("nome_usuario"),
                        formatarData((java.time.LocalDate) item.get("data_devolucao")),
                        item.get("dias_atraso"),
                        item.get("status"));
            }
        }
        Util.pausar();
    }

    private void mostrarHistoricoEmprestimosUsuario() {
        Util.limparTela();
        System.out.println("\n=== HISTÓRICO DE EMPRÉSTIMOS POR USUÁRIO ===");
        String nome = Util.lerString("Nome do usuário (ou parte): ");

        List<Map<String, Object>> historico = service.buscarHistoricoEmprestimosUsuario(nome);
        if (historico.isEmpty()) {
            System.out.println("Nenhum registro encontrado para o filtro informado.");
        } else {
            System.out.printf("%-5s %-30s %-20s %-12s %-12s %-8s%n",
                    "ID", "Livro", "Funcionário", "Empréstimo", "Devolução", "Status");
            System.out.println("-".repeat(100));

            for (Map<String, Object> registro : historico) {
                System.out.printf("%-5d %-30.30s %-20.20s %-12s %-12s %-8s%n",
                        registro.get("id_emprestimo"),
                        registro.get("titulo_livro"),
                        registro.get("funcionario_registro"),
                        formatarData((java.time.LocalDate) registro.get("data_emprestimo")),
                        formatarData((java.time.LocalDate) registro.get("data_devolucao")),
                        registro.get("status"));
            }
        }
        Util.pausar();
    }

    private void imprimirTabelaEmprestimos(List<Emprestimo> emprestimos) {
        System.out.printf("%-5s %-8s %-8s %-12s %-12s %-10s%n",
                "ID", "Livro", "Usuário", "Empréstimo", "Devolução", "Status");
        System.out.println("-".repeat(70));

        for (Emprestimo emprestimo : emprestimos) {
            System.out.printf("%-5d %-8d %-8d %-12s %-12s %-10s%n",
                    emprestimo.getId(),
                    emprestimo.getIdLivro(),
                    emprestimo.getIdUsuario(),
                    formatarData(emprestimo.getDataEmprestimo()),
                    formatarData(emprestimo.getDataDevolucao()),
                    emprestimo.getStatus());
        }
    }

    private void menuFuncionarios() {
        while (true) {
            Util.limparTela();
            System.out.println("\n=== GERENCIAMENTO DE FUNCIONÁRIOS ===");
            System.out.println("1. Cadastrar Funcionário");
            System.out.println("2. Listar Funcionários");
            System.out.println("3. Buscar Funcionário por Nome");
            System.out.println("4. Atualizar Funcionário");
            System.out.println("5. Excluir Funcionário");
            System.out.println("0. Voltar");
            System.out.println();

            int opcao = Util.lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrarFuncionario();
                case 2 -> listarFuncionarios();
                case 3 -> buscarFuncionariosPorNome();
                case 4 -> atualizarFuncionario();
                case 5 -> excluirFuncionario();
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

    private void cadastrarFuncionario() {
        Util.limparTela();
        System.out.println("\n=== CADASTRAR FUNCIONÁRIO ===");

        String nome = Util.lerString("Nome: ");
        String cargo = Util.lerString("Cargo: ");
        String login = Util.lerString("Login: ");
        String senha = Util.lerString("Senha (mín. 6 caracteres): ");

        if (service.cadastrarFuncionario(nome, cargo, login, senha)) {
            System.out.println("Funcionário cadastrado com sucesso!");
        } else {
            System.out.println("Falha ao cadastrar funcionário.");
        }
        Util.pausar();
    }

    private void listarFuncionarios() {
        Util.limparTela();
        System.out.println("\n=== LISTA DE FUNCIONÁRIOS ===");

        List<Funcionario> funcionarios = service.listarFuncionarios();
        if (funcionarios.isEmpty()) {
            System.out.println("Nenhum funcionário cadastrado.");
        } else {
            System.out.printf("%-5s %-25s %-20s %-20s%n", "ID", "Nome", "Cargo", "Login");
            System.out.println("-".repeat(80));
            for (Funcionario funcionario : funcionarios) {
                System.out.printf("%-5d %-25.25s %-20.20s %-20.20s%n",
                        funcionario.getId(),
                        funcionario.getNome(),
                        funcionario.getCargo(),
                        funcionario.getLogin());
            }
        }
        Util.pausar();
    }

    private void buscarFuncionariosPorNome() {
        Util.limparTela();
        System.out.println("\n=== BUSCAR FUNCIONÁRIO POR NOME ===");
        String termo = Util.lerString("Digite o nome (ou parte): ");

        List<Funcionario> funcionarios = service.buscarFuncionariosPorNome(termo);
        if (funcionarios.isEmpty()) {
            System.out.println("Nenhum funcionário encontrado.");
        } else {
            System.out.printf("%-5s %-25s %-20s %-20s%n", "ID", "Nome", "Cargo", "Login");
            System.out.println("-".repeat(80));
            for (Funcionario funcionario : funcionarios) {
                System.out.printf("%-5d %-25.25s %-20.20s %-20.20s%n",
                        funcionario.getId(),
                        funcionario.getNome(),
                        funcionario.getCargo(),
                        funcionario.getLogin());
            }
        }
        Util.pausar();
    }

    private void atualizarFuncionario() {
        Util.limparTela();
        System.out.println("\n=== ATUALIZAR FUNCIONÁRIO ===");

        int id = Util.lerInteiro("Digite o ID do funcionário: ");
        Funcionario funcionario = service.buscarFuncionarioPorId(id);

        if (funcionario == null) {
            System.out.println("Funcionário não encontrado.");
            Util.pausar();
            return;
        }

        System.out.println("Nome atual: " + funcionario.getNome());
        String nome = Util.lerString("Novo nome (Enter para manter): ");
        if (nome.isBlank()) nome = funcionario.getNome();

        System.out.println("Cargo atual: " + funcionario.getCargo());
        String cargo = Util.lerString("Novo cargo (Enter para manter): ");
        if (cargo.isBlank()) cargo = funcionario.getCargo();

        System.out.println("Login atual: " + funcionario.getLogin());
        String login = Util.lerString("Novo login (Enter para manter): ");
        if (login.isBlank()) login = funcionario.getLogin();

        String senha = Util.lerString("Nova senha (Enter para manter a atual): ");

        if (service.atualizarFuncionario(id, nome, cargo, login, senha)) {
            System.out.println("Funcionário atualizado com sucesso!");
        } else {
            System.out.println("Falha ao atualizar funcionário.");
        }
        Util.pausar();
    }

    private void excluirFuncionario() {
        Util.limparTela();
        System.out.println("\n=== EXCLUIR FUNCIONÁRIO ===");

        int id = Util.lerInteiro("Digite o ID do funcionário: ");
        Funcionario funcionario = service.buscarFuncionarioPorId(id);

        if (funcionario == null) {
            System.out.println("Funcionário não encontrado.");
            Util.pausar();
            return;
        }

        System.out.println("Funcionário: " + funcionario.getNome() + " (" + funcionario.getLogin() + ")");
        String confirmacao = Util.lerString("Confirma exclusão? (S/N): ");
        if (confirmacao.equalsIgnoreCase("S")) {
            if (service.excluirFuncionario(id)) {
                System.out.println("Funcionário excluído com sucesso!");
            } else {
                System.out.println("Não foi possível excluir o funcionário.");
            }
        } else {
            System.out.println("Operação cancelada.");
        }
        Util.pausar();
    }

    private void menuRelatorios() {
        Util.limparTela();
        System.out.println("\n=== RELATÓRIOS ===");
        service.mostrarRelatorioGeral();
        Util.pausar();
    }

    private String formatarData(java.time.LocalDate data) {
        return data == null ? "-" : data.toString();
    }
}
