package com.exemplo.service;

import com.exemplo.dao.*;
import com.exemplo.model.*;
import com.exemplo.util.HashUtil;
import com.exemplo.util.Util;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class BibliotecaService {
    private final LivroDAO livroDAO;
    private final UsuarioDAO usuarioDAO;
    private final FuncionarioDAO funcionarioDAO;
    private final EmprestimoDAO emprestimoDAO;
    private final AuditoriaDAO auditoriaDAO;
    private final ConsultaDAO consultaDAO;

    // Funcionário logado atualmente
    private Funcionario funcionarioLogado;
    // Usuário (Cliente) logado atualmente
    private Usuario clienteLogado;

    public BibliotecaService() {
        this.livroDAO = new LivroDAO();
        this.usuarioDAO = new UsuarioDAO();
        this.funcionarioDAO = new FuncionarioDAO();
        this.emprestimoDAO = new EmprestimoDAO();
        this.auditoriaDAO = new AuditoriaDAO();
        this.consultaDAO = new ConsultaDAO();
    }

    // ==========================================
    // AUTENTICAÇÃO
    // ==========================================

    public boolean fazerLogin(String login, String senha) {
        try {
            Funcionario funcionario = funcionarioDAO.autenticar(login, senha);
            if (funcionario != null) {
                this.funcionarioLogado = funcionario;
                this.clienteLogado = null;
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fazer login: " + e.getMessage());
        }
        return false;
    }

    public boolean fazerLoginCliente(String loginOuEmail, String senha) {
        try {
            Usuario usuario = usuarioDAO.autenticar(loginOuEmail, senha);
            if (usuario != null) {
                this.clienteLogado = usuario;
                this.funcionarioLogado = null;
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fazer login de cliente: " + e.getMessage());
        }
        return false;
    }

    public void fazerLogout() {
        this.funcionarioLogado = null;
        this.clienteLogado = null;
    }

    public Funcionario getFuncionarioLogado() {
        return funcionarioLogado;
    }

    public Usuario getClienteLogado() {
        return clienteLogado;
    }

    public boolean isUsuarioLogado() {
        return funcionarioLogado != null;
    }
    
    public boolean isClienteLogado() {
        return clienteLogado != null;
    }

    // ==========================================
    // GERENCIAMENTO DE LIVROS
    // ==========================================

    public boolean cadastrarLivro(String titulo, String autor, String editora, String genero, int ano, String isbn, int quantidade) {
        if (!isUsuarioLogado()) {
            System.out.println("Erro: Usuário não está logado.");
            return false;
        }

        try {
            // Validações
            if (titulo == null || titulo.trim().isEmpty()) {
                System.out.println("Erro: Título é obrigatório.");
                return false;
            }

            if (autor == null || autor.trim().isEmpty()) {
                System.out.println("Erro: Autor é obrigatório.");
                return false;
            }

            if (isbn == null || isbn.trim().isEmpty()) {
                System.out.println("Erro: ISBN é obrigatório.");
                return false;
            }

            if (livroDAO.isbnExiste(isbn)) {
                System.out.println("Erro: ISBN já cadastrado.");
                return false;
            }

            if (quantidade < 0) {
                System.out.println("Erro: Quantidade não pode ser negativa.");
                return false;
            }

            // Criar e salvar livro
            Livro livro = new Livro(titulo, autor, editora, genero, ano, isbn, quantidade);
            return livroDAO.inserir(livro);

        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar livro: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarLivro(int id, String titulo, String autor, String editora, String genero, int ano, String isbn, int quantidade) {
        if (!isUsuarioLogado()) {
            System.out.println("Erro: Usuário não está logado.");
            return false;
        }

        try {
            // Verificar se livro existe
            Livro livroExistente = livroDAO.buscarPorId(id);
            if (livroExistente == null) {
                System.out.println("Erro: Livro não encontrado.");
                return false;
            }

            // Validações
            if (titulo == null || titulo.trim().isEmpty()) {
                System.out.println("Erro: Título é obrigatório.");
                return false;
            }

            if (autor == null || autor.trim().isEmpty()) {
                System.out.println("Erro: Autor é obrigatório.");
                return false;
            }

            if (isbn == null || isbn.trim().isEmpty()) {
                System.out.println("Erro: ISBN é obrigatório.");
                return false;
            }

            if (livroDAO.isbnExiste(isbn, id)) {
                System.out.println("Erro: ISBN já cadastrado para outro livro.");
                return false;
            }

            if (quantidade < 0) {
                System.out.println("Erro: Quantidade não pode ser negativa.");
                return false;
            }

            // Atualizar livro
            Livro livro = new Livro(id, titulo, autor, editora, genero, ano, isbn, quantidade);
            return livroDAO.atualizar(livro);

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar livro: " + e.getMessage());
            return false;
        }
    }

    public boolean excluirLivro(int id) {
        if (!isUsuarioLogado()) {
            System.out.println("Erro: Usuário não está logado.");
            return false;
        }

        try {
            // Verificar se livro existe
            Livro livro = livroDAO.buscarPorId(id);
            if (livro == null) {
                System.out.println("Erro: Livro não encontrado.");
                return false;
            }

            // Verificar se há empréstimos pendentes
            List<Emprestimo> emprestimosPendentes = emprestimoDAO.buscarPorLivro(id);
            boolean temPendentes = emprestimosPendentes.stream()
                    .anyMatch(e -> e.getStatus() == Emprestimo.StatusEmprestimo.PENDENTE);

            if (temPendentes) {
                System.out.println("Erro: Não é possível excluir livro com empréstimos pendentes.");
                return false;
            }

            return livroDAO.excluir(id);

        } catch (SQLException e) {
            System.err.println("Erro ao excluir livro: " + e.getMessage());
            return false;
        }
    }

    public List<Livro> listarLivros() {
        try {
            return livroDAO.listarTodos();
        } catch (SQLException e) {
            System.err.println("Erro ao listar livros: " + e.getMessage());
            return List.of();
        }
    }

    public List<Livro> buscarLivrosPorTitulo(String titulo) {
        try {
            return livroDAO.buscarPorTitulo(titulo);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar livros: " + e.getMessage());
            return List.of();
        }
    }

    public List<Livro> listarLivrosDisponiveis() {
        try {
            return livroDAO.buscarDisponiveis();
        } catch (SQLException e) {
            System.err.println("Erro ao listar livros disponíveis: " + e.getMessage());
            return List.of();
        }
    }

    public Livro buscarLivroPorId(int id) {
        try {
            return livroDAO.buscarPorId(id);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar livro: " + e.getMessage());
            return null;
        }
    }

    // ==========================================
    // GERENCIAMENTO DE USUÁRIOS
    // ==========================================

    public boolean cadastrarUsuario(String nome, String email, String cpf, String telefone) {
        return cadastrarUsuario(nome, email, cpf, telefone, null);
    }

    public boolean cadastrarUsuario(String nome, String email, String cpf, String telefone, String senha) {
        // Verifica login APENAS se for cadastro interno (senha null ou via painel admin)
        // Se senha for fornecida (auto-cadastro), permitimos sem login de funcionário?
        // O requisito é "alterar entre Usuario e funcionario". Se o usuário está se cadastrando na tela de login,
        // ele NÃO está logado.
        // Então: Se senha != null (auto-cadastro), pulamos a verificação de isUsuarioLogado
        // OU criamos um método autoCadastroUsuario.
        
        if (senha == null && !isUsuarioLogado()) {
             System.out.println("Erro: Usuário não está logado.");
             return false;
        }

        try {
            // Validações
            if (nome == null || nome.trim().isEmpty()) {
                System.out.println("Erro: Nome é obrigatório.");
                return false;
            }

            if (email == null || email.trim().isEmpty()) {
                System.out.println("Erro: Email é obrigatório.");
                return false;
            }

            if (!Util.validarEmail(email)) {
                System.out.println("Erro: Email inválido.");
                return false;
            }

            if (cpf == null || cpf.trim().isEmpty()) {
                System.out.println("Erro: CPF é obrigatório.");
                return false;
            }

            if (!Util.validarCPF(cpf)) {
                System.out.println("Erro: CPF inválido.");
                return false;
            }

            if (usuarioDAO.emailExiste(email)) {
                System.out.println("Erro: Email já cadastrado.");
                return false;
            }

            if (usuarioDAO.cpfExiste(cpf)) {
                System.out.println("Erro: CPF já cadastrado.");
                return false;
            }

            // Criar e salvar usuário
            Usuario usuario = new Usuario(nome, email, cpf, telefone);
            if (senha != null && !senha.isBlank()) {
                usuario.setSenhaHash(HashUtil.md5(senha));
            }
            return usuarioDAO.inserir(usuario);

        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar usuário: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarUsuario(int id, String nome, String email, String cpf, String telefone) {
        if (!isUsuarioLogado()) {
            System.out.println("Erro: Usuário não está logado.");
            return false;
        }

        try {
            // Verificar se usuário existe
            Usuario usuarioExistente = usuarioDAO.buscarPorId(id);
            if (usuarioExistente == null) {
                System.out.println("Erro: Usuário não encontrado.");
                return false;
            }

            // Validações
            if (nome == null || nome.trim().isEmpty()) {
                System.out.println("Erro: Nome é obrigatório.");
                return false;
            }

            if (email == null || email.trim().isEmpty()) {
                System.out.println("Erro: Email é obrigatório.");
                return false;
            }

            if (!Util.validarEmail(email)) {
                System.out.println("Erro: Email inválido.");
                return false;
            }

            if (cpf == null || cpf.trim().isEmpty()) {
                System.out.println("Erro: CPF é obrigatório.");
                return false;
            }

            if (!Util.validarCPF(cpf)) {
                System.out.println("Erro: CPF inválido.");
                return false;
            }

            if (usuarioDAO.emailExiste(email, id)) {
                System.out.println("Erro: Email já cadastrado para outro usuário.");
                return false;
            }

            if (usuarioDAO.cpfExiste(cpf, id)) {
                System.out.println("Erro: CPF já cadastrado para outro usuário.");
                return false;
            }

            // Atualizar usuário
            Usuario usuario = new Usuario(id, nome, email, cpf, telefone);
            return usuarioDAO.atualizar(usuario);

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar usuário: " + e.getMessage());
            return false;
        }
    }

    public boolean excluirUsuario(int id) {
        if (!isUsuarioLogado()) {
            System.out.println("Erro: Usuário não está logado.");
            return false;
        }

        try {
            // Verificar se usuário existe
            Usuario usuario = usuarioDAO.buscarPorId(id);
            if (usuario == null) {
                System.out.println("Erro: Usuário não encontrado.");
                return false;
            }

            // Verificar se há empréstimos pendentes
            List<Emprestimo> emprestimosPendentes = emprestimoDAO.buscarPorUsuario(id);
            boolean temPendentes = emprestimosPendentes.stream()
                    .anyMatch(e -> e.getStatus() == Emprestimo.StatusEmprestimo.PENDENTE);

            if (temPendentes) {
                System.out.println("Erro: Não é possível excluir usuário com empréstimos pendentes.");
                return false;
            }

            return usuarioDAO.excluir(id);

        } catch (SQLException e) {
            System.err.println("Erro ao excluir usuário: " + e.getMessage());
            return false;
        }
    }

    public List<Usuario> listarUsuarios() {
        try {
            return usuarioDAO.listarTodos();
        } catch (SQLException e) {
            System.err.println("Erro ao listar usuários: " + e.getMessage());
            return List.of();
        }
    }

    public List<Usuario> buscarUsuariosPorNome(String nome) {
        try {
            return usuarioDAO.buscarPorNome(nome);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuários: " + e.getMessage());
            return List.of();
        }
    }

    public Usuario buscarUsuarioPorId(int id) {
        try {
            return usuarioDAO.buscarPorId(id);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário: " + e.getMessage());
            return null;
        }
    }

    // ==========================================
    // GERENCIAMENTO DE FUNCIONÁRIOS
    // ==========================================

    public boolean cadastrarFuncionario(String nome, String cargo, String login, String senha) {
        if (!isUsuarioLogado()) {
            System.out.println("Erro: Usuário não está logado.");
            return false;
        }
        return cadastrarFuncionarioInternal(nome, cargo, login, senha);
    }

    public boolean autoCadastroFuncionario(String nome, String cargo, String login, String senha) {
        return cadastrarFuncionarioInternal(nome, cargo, login, senha);
    }

    private boolean cadastrarFuncionarioInternal(String nome, String cargo, String login, String senha) {
        try {
            if (nome == null || nome.trim().isEmpty()) {
                System.out.println("Erro: Nome é obrigatório.");
                return false;
            }

            if (cargo == null || cargo.trim().isEmpty()) {
                System.out.println("Erro: Cargo é obrigatório.");
                return false;
            }

            if (login == null || login.trim().isEmpty()) {
                System.out.println("Erro: Login é obrigatório.");
                return false;
            }

            if (senha == null || senha.trim().length() < 6) {
                System.out.println("Erro: Senha deve ter ao menos 6 caracteres.");
                return false;
            }

            if (funcionarioDAO.loginExiste(login)) {
                System.out.println("Erro: Login já utilizado.");
                return false;
            }

            Funcionario funcionario = new Funcionario(nome, cargo, login, HashUtil.md5(senha));
            return funcionarioDAO.inserir(funcionario);
        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar funcionário: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarFuncionario(int id, String nome, String cargo, String login, String senha) {
        if (!isUsuarioLogado()) {
            System.out.println("Erro: Usuário não está logado.");
            return false;
        }

        try {
            Funcionario atual = funcionarioDAO.buscarPorId(id);
            if (atual == null) {
                System.out.println("Erro: Funcionário não encontrado.");
                return false;
            }

            if (nome == null || nome.trim().isEmpty()) {
                System.out.println("Erro: Nome é obrigatório.");
                return false;
            }

            if (cargo == null || cargo.trim().isEmpty()) {
                System.out.println("Erro: Cargo é obrigatório.");
                return false;
            }

            if (login == null || login.trim().isEmpty()) {
                System.out.println("Erro: Login é obrigatório.");
                return false;
            }

            if (funcionarioDAO.loginExiste(login, id)) {
                System.out.println("Erro: Login já utilizado por outro funcionário.");
                return false;
            }

            String senhaHash = (senha == null || senha.trim().isEmpty())
                    ? atual.getSenha()
                    : HashUtil.md5(senha);

            Funcionario funcionario = new Funcionario(id, nome, cargo, login, senhaHash);
            return funcionarioDAO.atualizar(funcionario);
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar funcionário: " + e.getMessage());
            return false;
        }
    }

    public boolean excluirFuncionario(int id) {
        if (!isUsuarioLogado()) {
            System.out.println("Erro: Usuário não está logado.");
            return false;
        }

        if (funcionarioLogado != null && funcionarioLogado.getId() == id) {
            System.out.println("Erro: Não é possível excluir o funcionário atualmente logado.");
            return false;
        }

        try {
            Funcionario funcionario = funcionarioDAO.buscarPorId(id);
            if (funcionario == null) {
                System.out.println("Erro: Funcionário não encontrado.");
                return false;
            }

            return funcionarioDAO.excluir(id);
        } catch (SQLException e) {
            System.err.println("Erro ao excluir funcionário: " + e.getMessage());
            return false;
        }
    }

    public List<Funcionario> listarFuncionarios() {
        try {
            return funcionarioDAO.listarTodos();
        } catch (SQLException e) {
            System.err.println("Erro ao listar funcionários: " + e.getMessage());
            return List.of();
        }
    }

    public List<Funcionario> buscarFuncionariosPorNome(String nome) {
        try {
            return funcionarioDAO.buscarPorNome(nome);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar funcionários: " + e.getMessage());
            return List.of();
        }
    }

    public Funcionario buscarFuncionarioPorId(int id) {
        try {
            return funcionarioDAO.buscarPorId(id);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar funcionário: " + e.getMessage());
            return null;
        }
    }

    // ==========================================
    // GERENCIAMENTO DE EMPRÉSTIMOS
    // ==========================================

    public String registrarEmprestimo(int idLivro, int idUsuario) {
        if (!isUsuarioLogado()) {
            return "Erro: Usuário não está logado.";
        }

        try {
            return emprestimoDAO.registrarEmprestimo(idLivro, idUsuario, funcionarioLogado.getId());
        } catch (SQLException e) {
            System.err.println("Erro ao registrar empréstimo: " + e.getMessage());
            return "Erro ao registrar empréstimo: " + e.getMessage();
        }
    }

    public String registrarDevolucao(int idLivro, int idUsuario) {
        if (!isUsuarioLogado()) {
            return "Erro: Usuário não está logado.";
        }

        try {
            return emprestimoDAO.registrarDevolucao(idLivro, idUsuario, funcionarioLogado.getId());
        } catch (SQLException e) {
            System.err.println("Erro ao registrar devolução: " + e.getMessage());
            return "Erro ao registrar devolução: " + e.getMessage();
        }
    }

    public List<Emprestimo> listarEmprestimos() {
        try {
            return emprestimoDAO.listarTodos();
        } catch (SQLException e) {
            System.err.println("Erro ao listar empréstimos: " + e.getMessage());
            return List.of();
        }
    }

    public List<Emprestimo> listarEmprestimosPendentes() {
        try {
            return emprestimoDAO.buscarPendentes();
        } catch (SQLException e) {
            System.err.println("Erro ao listar empréstimos pendentes: " + e.getMessage());
            return List.of();
        }
    }

    public List<Map<String, Object>> listarEmprestimosVencidos() {
        try {
            return consultaDAO.listarEmprestimosVencidos();
        } catch (SQLException e) {
            System.err.println("Erro ao listar empréstimos vencidos: " + e.getMessage());
            return List.of();
        }
    }

    public List<Map<String, Object>> buscarHistoricoEmprestimosUsuario(String nomeUsuario) {
        try {
            return consultaDAO.buscarHistoricoUsuario(nomeUsuario);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar histórico: " + e.getMessage());
            return List.of();
        }
    }

    // ==========================================
    // CONSULTAS E AUDITORIA (NOVOS MÉTODOS)
    // ==========================================

    public List<Auditoria> listarAuditoria() {
        try {
            return auditoriaDAO.listarTodos();
        } catch (SQLException e) {
            System.err.println("Erro ao listar auditoria: " + e.getMessage());
            return List.of();
        }
    }

    public List<Livro> listarLivrosDisponiveisView() {
        try {
            return consultaDAO.listarLivrosDisponiveis();
        } catch (SQLException e) {
            System.err.println("Erro ao listar livros disponíveis (view): " + e.getMessage());
            return List.of();
        }
    }

    public List<Map<String, Object>> listarEmprestimosVencidosView() {
        try {
            return consultaDAO.listarEmprestimosVencidos();
        } catch (SQLException e) {
            System.err.println("Erro ao listar empréstimos vencidos (view): " + e.getMessage());
            return List.of();
        }
    }

    // ==========================================
    // RELATÓRIOS E ESTATÍSTICAS
    // ==========================================

    public void mostrarRelatorioGeral() {
        try {
            System.out.println("\n=== RELATÓRIO GERAL DA BIBLIOTECA ===");

            // Contar livros
            List<Livro> livros = livroDAO.listarTodos();
            int totalLivros = livros.size();
            int livrosDisponiveis = (int) livros.stream().filter(l -> l.getQuantidadeDisponivel() > 0).count();

            System.out.println("Livros: " + totalLivros + " cadastrados, " + livrosDisponiveis + " disponíveis");

            // Contar usuários
            List<Usuario> usuarios = usuarioDAO.listarTodos();
            System.out.println("Usuários cadastrados: " + usuarios.size());

            // Contar empréstimos
            List<Emprestimo> emprestimos = emprestimoDAO.listarTodos();
            int emprestimosAtivos = (int) emprestimos.stream()
                    .filter(e -> e.getStatus() == Emprestimo.StatusEmprestimo.PENDENTE).count();
            int emprestimosVencidos = emprestimoDAO.buscarEmprestimosVencidos().size();

            System.out.println("Empréstimos ativos: " + emprestimosAtivos);
            System.out.println("Empréstimos vencidos: " + emprestimosVencidos);

        } catch (SQLException e) {
            System.err.println("Erro ao gerar relatório: " + e.getMessage());
        }
    }
}
