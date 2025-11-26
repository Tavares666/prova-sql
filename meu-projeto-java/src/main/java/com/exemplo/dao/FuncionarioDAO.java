package com.exemplo.dao;

import com.exemplo.model.Funcionario;
import com.exemplo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO {

    // CREATE - Inserir novo funcionário
    public boolean inserir(Funcionario funcionario) throws SQLException {
        String sql = "INSERT INTO FUNCIONARIO (NOME, CARGO, LOGIN, SENHA) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, funcionario.getNome());
            stmt.setString(2, funcionario.getCargo());
            stmt.setString(3, funcionario.getLogin());
            stmt.setString(4, funcionario.getSenha());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        funcionario.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    // READ - Buscar funcionário por ID
    public Funcionario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM FUNCIONARIO WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarFuncionarioFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // READ - Listar todos os funcionários
    public List<Funcionario> listarTodos() throws SQLException {
        String sql = "SELECT * FROM FUNCIONARIO ORDER BY NOME";
        List<Funcionario> funcionarios = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                funcionarios.add(criarFuncionarioFromResultSet(rs));
            }
        }
        return funcionarios;
    }

    // READ - Buscar funcionários por nome (parcial)
    public List<Funcionario> buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT * FROM FUNCIONARIO WHERE NOME LIKE ? ORDER BY NOME";
        List<Funcionario> funcionarios = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nome + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    funcionarios.add(criarFuncionarioFromResultSet(rs));
                }
            }
        }
        return funcionarios;
    }

    // READ - Buscar funcionário por login
    public Funcionario buscarPorLogin(String login) throws SQLException {
        String sql = "SELECT * FROM FUNCIONARIO WHERE LOGIN = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, login);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarFuncionarioFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // READ - Autenticar funcionário (login e senha)
    public Funcionario autenticar(String login, String senha) throws SQLException {
        String sql = "SELECT * FROM FUNCIONARIO WHERE LOGIN = ? AND SENHA = MD5(?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, login);
            stmt.setString(2, senha);

            try (ResultSet rs = stmt.executeQuery()) {
                System.out.println("Autenticando funcionário...");
                System.out.println(rs);

                if (rs.next()) {
                    return criarFuncionarioFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // UPDATE - Atualizar funcionário
    public boolean atualizar(Funcionario funcionario) throws SQLException {
        String sql = "UPDATE FUNCIONARIO SET NOME = ?, CARGO = ?, LOGIN = ?, SENHA = ? WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, funcionario.getNome());
            stmt.setString(2, funcionario.getCargo());
            stmt.setString(3, funcionario.getLogin());
            stmt.setString(4, funcionario.getSenha());
            stmt.setInt(5, funcionario.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    // UPDATE - Atualizar apenas senha
    public boolean atualizarSenha(int id, String novaSenha) throws SQLException {
        String sql = "UPDATE FUNCIONARIO SET SENHA = MD5(?) WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, novaSenha);
            stmt.setInt(2, id);

            return stmt.executeUpdate() > 0;
        }
    }

    // DELETE - Excluir funcionário
    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM FUNCIONARIO WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    // Método auxiliar para criar objeto Funcionario a partir do ResultSet
    private Funcionario criarFuncionarioFromResultSet(ResultSet rs) throws SQLException {
        Funcionario funcionario = new Funcionario();
        funcionario.setId(rs.getInt("ID"));
        funcionario.setNome(rs.getString("NOME"));
        funcionario.setCargo(rs.getString("CARGO"));
        funcionario.setLogin(rs.getString("LOGIN"));
        funcionario.setSenha(rs.getString("SENHA"));
        return funcionario;
    }

    // Método para verificar se login já existe
    public boolean loginExiste(String login) throws SQLException {
        String sql = "SELECT COUNT(*) FROM FUNCIONARIO WHERE LOGIN = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, login);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Método para verificar se login já existe (excluindo um ID específico)
    public boolean loginExiste(String login, int excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM FUNCIONARIO WHERE LOGIN = ? AND ID != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, login);
            stmt.setInt(2, excluirId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}
