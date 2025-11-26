package com.exemplo.dao;

import com.exemplo.model.Livro;
import com.exemplo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivroDAO {

    // CREATE - Inserir novo livro
    public boolean inserir(Livro livro) throws SQLException {
        String sql = "INSERT INTO LIVRO (TITULO, AUTOR, EDITORA, GENERO, ANO, ISBN, QUANTIDADE_DISPONIVEL) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setString(3, livro.getEditora());
            stmt.setString(4, livro.getGenero());
            stmt.setInt(5, livro.getAno());
            stmt.setString(6, livro.getIsbn());
            stmt.setInt(7, livro.getQuantidadeDisponivel());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        livro.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    // READ - Buscar livro por ID
    public Livro buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM LIVRO WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarLivroFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // READ - Listar todos os livros
    public List<Livro> listarTodos() throws SQLException {
        String sql = "SELECT * FROM LIVRO ORDER BY TITULO";
        List<Livro> livros = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                livros.add(criarLivroFromResultSet(rs));
            }
        }
        return livros;
    }

    // READ - Buscar livros por título (parcial)
    public List<Livro> buscarPorTitulo(String titulo) throws SQLException {
        String sql = "SELECT * FROM LIVRO WHERE TITULO LIKE ? ORDER BY TITULO";
        List<Livro> livros = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + titulo + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    livros.add(criarLivroFromResultSet(rs));
                }
            }
        }
        return livros;
    }

    // READ - Buscar livros disponíveis
    public List<Livro> buscarDisponiveis() throws SQLException {
        String sql = "SELECT * FROM LIVROS_DISPONIVEIS ORDER BY TITULO";
        List<Livro> livros = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                livros.add(criarLivroFromResultSet(rs));
            }
        }
        return livros;
    }

    // UPDATE - Atualizar livro
    public boolean atualizar(Livro livro) throws SQLException {
        String sql = "UPDATE LIVRO SET TITULO = ?, AUTOR = ?, EDITORA = ?, GENERO = ?, ANO = ?, ISBN = ?, QUANTIDADE_DISPONIVEL = ? WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setString(3, livro.getEditora());
            stmt.setString(4, livro.getGenero());
            stmt.setInt(5, livro.getAno());
            stmt.setString(6, livro.getIsbn());
            stmt.setInt(7, livro.getQuantidadeDisponivel());
            stmt.setInt(8, livro.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    // DELETE - Excluir livro
    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM LIVRO WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    // Método auxiliar para criar objeto Livro a partir do ResultSet
    private Livro criarLivroFromResultSet(ResultSet rs) throws SQLException {
        Livro livro = new Livro();
        livro.setId(rs.getInt("ID"));
        livro.setTitulo(rs.getString("TITULO"));
        livro.setAutor(rs.getString("AUTOR"));
        livro.setEditora(rs.getString("EDITORA"));
        livro.setGenero(rs.getString("GENERO"));
        livro.setAno(rs.getInt("ANO"));
        livro.setIsbn(rs.getString("ISBN"));
        livro.setQuantidadeDisponivel(rs.getInt("QUANTIDADE_DISPONIVEL"));
        return livro;
    }

    // Método para verificar se ISBN já existe
    public boolean isbnExiste(String isbn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM LIVRO WHERE ISBN = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Método para verificar se ISBN já existe (excluindo um ID específico)
    public boolean isbnExiste(String isbn, int excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM LIVRO WHERE ISBN = ? AND ID != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);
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
