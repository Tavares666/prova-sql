package com.exemplo.service;

import com.exemplo.dao.CompraDAO;
import com.exemplo.dao.EmprestimoDAO;
import com.exemplo.dao.LivroDAO;
import com.exemplo.dao.UsuarioDAO;
import com.exemplo.model.Compra;
import com.exemplo.model.Emprestimo;
import com.exemplo.model.Livro;
import com.exemplo.model.Usuario;
import com.exemplo.model.dto.ResumoCompraUsuario;
import com.exemplo.model.dto.ResumoEmprestimoUsuario;
import com.exemplo.util.HashUtil;
import com.exemplo.util.Util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PortalUsuarioService {

    private static final BigDecimal MULTA_DIARIA = new BigDecimal("2.50");

    private final UsuarioDAO usuarioDAO;
    private final EmprestimoDAO emprestimoDAO;
    private final LivroDAO livroDAO;
    private final CompraDAO compraDAO;

    public PortalUsuarioService() {
        this.usuarioDAO = new UsuarioDAO();
        this.emprestimoDAO = new EmprestimoDAO();
        this.livroDAO = new LivroDAO();
        this.compraDAO = new CompraDAO();
    }

    public Usuario autenticar(String login, String senha) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Informe seu e-mail ou CPF para fazer login.");
        }

        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Informe a senha para fazer login.");
        }

        try {
            Usuario usuario = usuarioDAO.autenticar(login.trim(), senha);
            if (usuario == null) {
                throw new IllegalArgumentException("Credenciais inválidas. Verifique login e senha.");
            }
            return usuario;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao autenticar usuário.", e);
        }
    }

    public Usuario registrarUsuario(String nome, String email, String cpf, String telefone, String senha) {
        validarDadosDeCadastro(nome, email, cpf, senha);

        try {
            if (usuarioDAO.emailExiste(email)) {
                throw new IllegalArgumentException("Email já cadastrado. Tente fazer login.");
            }

            if (usuarioDAO.cpfExiste(cpf)) {
                throw new IllegalArgumentException("CPF já cadastrado. Tente fazer login.");
            }

            Usuario usuario = new Usuario(nome, email, cpf, telefone);
            usuario.setSenhaHash(HashUtil.md5(senha));

            boolean inserido = usuarioDAO.inserir(usuario);
            if (!inserido) {
                throw new RuntimeException("Não foi possível concluir o cadastro. Tente novamente.");
            }
            return usuario;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar usuário.", e);
        }
    }

    public List<ResumoEmprestimoUsuario> consultarEmprestimos(int idUsuario) {
        try {
            List<Emprestimo> emprestimos = emprestimoDAO.buscarPorUsuario(idUsuario);
            Map<Integer, Livro> cacheLivros = new HashMap<>();
            List<ResumoEmprestimoUsuario> resumos = new ArrayList<>();

            for (Emprestimo emprestimo : emprestimos) {
                Livro livro = cacheLivros.computeIfAbsent(emprestimo.getIdLivro(), this::buscarLivroSilenciosamente);
                String titulo = livro != null ? livro.getTitulo() : "Livro #" + emprestimo.getIdLivro();

                long diasAtraso = calcularDiasAtraso(emprestimo);
                BigDecimal multa = diasAtraso > 0
                        ? MULTA_DIARIA.multiply(BigDecimal.valueOf(diasAtraso)).setScale(2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;

                resumos.add(new ResumoEmprestimoUsuario(
                        titulo,
                        emprestimo.getDataEmprestimo(),
                        emprestimo.getDataDevolucao(),
                        emprestimo.getStatus(),
                        diasAtraso,
                        multa
                ));
            }
            return resumos;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar empréstimos do usuário.", e);
        }
    }

    public List<ResumoCompraUsuario> consultarCompras(int idUsuario) {
        try {
            List<Compra> compras = compraDAO.listarPorUsuario(idUsuario);
            List<ResumoCompraUsuario> resumos = new ArrayList<>();

            for (Compra compra : compras) {
                String titulo = compra.getLivro() != null ? compra.getLivro().getTitulo() : "Livro #" + compra.getIdLivro();
                resumos.add(new ResumoCompraUsuario(
                        titulo,
                        compra.getDataCompra(),
                        compra.getValor(),
                        compra.getStatus()
                ));
            }
            return resumos;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar compras do usuário.", e);
        }
    }

    public BigDecimal calcularTotalMultas(List<ResumoEmprestimoUsuario> resumos) {
        return resumos.stream()
                .map(ResumoEmprestimoUsuario::valorMulta)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void validarDadosDeCadastro(String nome, String email, String cpf, String senha) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("Informe um nome válido (mínimo 3 caracteres).");
        }

        if (!Util.validarEmail(email)) {
            throw new IllegalArgumentException("Informe um email válido.");
        }

        if (!Util.validarCPF(cpf)) {
            throw new IllegalArgumentException("Informe um CPF válido no formato 000.000.000-00.");
        }

        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve possuir ao menos 6 caracteres.");
        }
    }

    private long calcularDiasAtraso(Emprestimo emprestimo) {
        LocalDate dataPrevista = emprestimo.getDataDevolucao();
        if (dataPrevista == null) {
            return 0;
        }

        if (emprestimo.getStatus() == Emprestimo.StatusEmprestimo.DEVOLVIDO) {
            return 0;
        }

        LocalDate hoje = LocalDate.now();
        if (hoje.isAfter(dataPrevista)) {
            return ChronoUnit.DAYS.between(dataPrevista, hoje);
        }
        return 0;
    }

    private Livro buscarLivroSilenciosamente(int idLivro) {
        try {
            return livroDAO.buscarPorId(idLivro);
        } catch (SQLException e) {
            return null;
        }
    }
}




