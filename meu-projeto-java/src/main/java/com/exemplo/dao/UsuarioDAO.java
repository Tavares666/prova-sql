package com.exemplo.dao;

import com.exemplo.model.Usuario;
import com.exemplo.util.DatabaseConnection;
import com.exemplo.util.HashUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private static final String SENHA_PADRAO = "biblioteca123";
    private static final String SENHA_PADRAO_HASH = HashUtil.md5(SENHA_PADRAO);

    // CREATE - Inserir novo usuário
    public boolean inserir(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO USUARIO (NOME, EMAIL, CPF, TELEFONE, SENHA_HASH) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getCpf());
            stmt.setString(4, usuario.getTelefone());
            stmt.setString(5, obterSenhaHashOuPadrao(usuario));

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        usuario.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    // READ - Buscar usuário por ID
    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM USUARIO WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarUsuarioFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // READ - Listar todos os usuários
    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT * FROM USUARIO ORDER BY NOME";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                usuarios.add(criarUsuarioFromResultSet(rs));
            }
        }
        return usuarios;
    }

    // READ - Buscar usuários por nome (parcial)
    public List<Usuario> buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT * FROM USUARIO WHERE NOME LIKE ? ORDER BY NOME";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nome + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(criarUsuarioFromResultSet(rs));
                }
            }
        }
        return usuarios;
    }

    // READ - Buscar usuário por CPF
    public Usuario buscarPorCPF(String cpf) throws SQLException {
        String sql = "SELECT * FROM USUARIO WHERE CPF = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarUsuarioFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // READ - Buscar usuário por email
    public Usuario buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT * FROM USUARIO WHERE EMAIL = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarUsuarioFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // UPDATE - Atualizar usuário
    public boolean atualizar(Usuario usuario) throws SQLException {
        String sql = "UPDATE USUARIO SET NOME = ?, EMAIL = ?, CPF = ?, TELEFONE = ? WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getCpf());
            stmt.setString(4, usuario.getTelefone());
            stmt.setInt(5, usuario.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    // DELETE - Excluir usuário
    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM USUARIO WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public Usuario autenticar(String loginOuCpfOuEmail, String senhaPlano) throws SQLException {
        String sql = "SELECT * FROM USUARIO WHERE (EMAIL = ? OR CPF = ?) AND SENHA_HASH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, loginOuCpfOuEmail);
            stmt.setString(2, loginOuCpfOuEmail);
            stmt.setString(3, HashUtil.md5(senhaPlano));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarUsuarioFromResultSet(rs);
                }
            }
        }
        return null;
    }

    public boolean atualizarSenha(int id, String novaSenhaEmPlano) throws SQLException {
        String sql = "UPDATE USUARIO SET SENHA_HASH = ? WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, HashUtil.md5(novaSenhaEmPlano));
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        }
    }

    // Método auxiliar para criar objeto Usuario a partir do ResultSet
    private Usuario criarUsuarioFromResultSet(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("ID"));
        usuario.setNome(rs.getString("NOME"));
        usuario.setEmail(rs.getString("EMAIL"));
        usuario.setCpf(rs.getString("CPF"));
        usuario.setTelefone(rs.getString("TELEFONE"));
        usuario.setSenhaHash(rs.getString("SENHA_HASH"));
        return usuario;
    }

    // Método para verificar se CPF já existe
    public boolean cpfExiste(String cpf) throws SQLException {
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE CPF = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Método para verificar se CPF já existe (excluindo um ID específico)
    public boolean cpfExiste(String cpf, int excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE CPF = ? AND ID != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            stmt.setInt(2, excluirId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Método para verificar se email já existe
    public boolean emailExiste(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE EMAIL = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Método para verificar se email já existe (excluindo um ID específico)
    public boolean emailExiste(String email, int excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE EMAIL = ? AND ID != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setInt(2, excluirId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private String obterSenhaHashOuPadrao(Usuario usuario) {
        if (usuario.getSenhaHash() == null || usuario.getSenhaHash().isBlank()) {
            return SENHA_PADRAO_HASH;
        }
        return usuario.getSenhaHash();
    }
}
