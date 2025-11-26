package com.exemplo.dao;

import com.exemplo.model.Livro;
import com.exemplo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConsultaDAO {

    // View: LIVROS_DISPONIVEIS
    public List<Livro> listarLivrosDisponiveis() throws SQLException {
        String sql = "SELECT * FROM LIVROS_DISPONIVEIS";
        List<Livro> livros = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Livro livro = new Livro();
                // A view pode ter colunas ligeiramente diferentes, mas geralmente mapeia para o modelo
                // Se a view tiver ID, usamos. Caso contrário, assumimos que as colunas batem.
                // O script SQL mostra que a view seleciona colunas especificas. Vamos tentar mapear.
                try {
                    livro.setId(rs.getInt("ID")); 
                } catch (SQLException e) {
                    // View pode não ter ID explícito dependendo da definição, mas no script tem.
                }
                livro.setTitulo(rs.getString("TITULO"));
                livro.setAutor(rs.getString("AUTOR"));
                livro.setEditora(rs.getString("EDITORA"));
                livro.setGenero(rs.getString("GENERO"));
                livro.setAno(rs.getInt("ANO"));
                livro.setIsbn(rs.getString("ISBN"));
                livro.setQuantidadeDisponivel(rs.getInt("QUANTIDADE_DISPONIVEL"));
                livros.add(livro);
            }
        }
        return livros;
    }

    // View: HISTORICO_EMPRESTIMOS_USUARIO
    public List<Map<String, Object>> buscarHistoricoUsuario(String nomeUsuario) throws SQLException {
        String sql = "SELECT * FROM HISTORICO_EMPRESTIMOS_USUARIO WHERE NOME_USUARIO LIKE ? ORDER BY DATA_EMPRESTIMO DESC";
        List<Map<String, Object>> historico = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nomeUsuario + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id_emprestimo", rs.getInt("ID_EMPRESTIMO"));
                    item.put("titulo_livro", rs.getString("TITULO_LIVRO"));
                    item.put("autor_livro", rs.getString("AUTOR_LIVRO"));
                    item.put("nome_usuario", rs.getString("NOME_USUARIO"));
                    item.put("email_usuario", rs.getString("EMAIL_USUARIO"));
                    item.put("funcionario_registro", rs.getString("FUNCIONARIO_REGISTROU"));
                    item.put("data_emprestimo", rs.getDate("DATA_EMPRESTIMO").toLocalDate());
                    Date dtDev = rs.getDate("DATA_DEVOLUCAO");
                    item.put("data_devolucao", dtDev != null ? dtDev.toLocalDate() : null);
                    item.put("status", rs.getString("STATUS"));
                    historico.add(item);
                }
            }
        }
        return historico;
    }

    // View: EMPRESTIMOS_VENCIDOS
    public List<Map<String, Object>> listarEmprestimosVencidos() throws SQLException {
        String sql = "SELECT * FROM EMPRESTIMOS_VENCIDOS";
        List<Map<String, Object>> lista = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("id_emprestimo", rs.getInt("ID_EMPRESTIMO"));
                item.put("titulo_livro", rs.getString("TITULO_LIVRO"));
                item.put("autor_livro", rs.getString("AUTOR_LIVRO"));
                item.put("nome_usuario", rs.getString("NOME_USUARIO"));
                item.put("email_usuario", rs.getString("EMAIL_USUARIO"));
                item.put("telefone", rs.getString("TELEFONE"));
                item.put("data_emprestimo", rs.getDate("DATA_EMPRESTIMO").toLocalDate());
                item.put("data_devolucao", rs.getDate("DATA_DEVOLUCAO").toLocalDate());
                item.put("dias_atraso", rs.getInt("DIAS_ATRASO"));
                item.put("status", rs.getString("STATUS"));
                lista.add(item);
            }
        }
        return lista;
    }
}
