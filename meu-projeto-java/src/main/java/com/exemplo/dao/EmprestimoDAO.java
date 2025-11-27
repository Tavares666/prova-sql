package com.exemplo.dao;

import com.exemplo.model.Emprestimo;
import com.exemplo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmprestimoDAO {

    // CREATE - Inserir novo empréstimo usando procedure
    public String registrarEmprestimo(int  idLivro, int idUsuario, int idFuncionario) throws SQLException {
        String sql = "{CALL RegistrarEmprestimo(?, ?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, idLivro);
            stmt.setInt(2, idUsuario);
            stmt.setInt(3, idFuncionario);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("MENSAGEM");
                }
            }
        }
        return "Erro ao registrar empréstimo";
    }

    // CREATE - Registrar devolução usando procedure
    public String registrarDevolucao(int idLivro, int idUsuario, int idFuncionario) throws SQLException {
        String sql = "{CALL RegistrarDevolucao(?, ?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, idLivro);
            stmt.setInt(2, idUsuario);
            stmt.setInt(3, idFuncionario);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("MENSAGEM");
                }
            }
        }
        return "Erro ao registrar devolução";
    }

    // CREATE - Inserir empréstimo manualmente (sem procedure)
    public boolean inserir(Emprestimo emprestimo) throws SQLException {
        String sql = "INSERT INTO EMPRESTIMO (ID_LIVRO, ID_USUARIO, ID_FUNCIONARIO, DATA_EMPRESTIMO, DATA_DEVOLUCAO, STATUS) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, emprestimo.getIdLivro());
            stmt.setInt(2, emprestimo.getIdUsuario());
            stmt.setInt(3, emprestimo.getIdFuncionario());
            stmt.setDate(4, Date.valueOf(emprestimo.getDataEmprestimo()));
            stmt.setDate(5, emprestimo.getDataDevolucao() != null ? Date.valueOf(emprestimo.getDataDevolucao()) : null);
            stmt.setString(6, emprestimo.getStatus().toString());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        emprestimo.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    // READ - Buscar empréstimo por ID
    public Emprestimo buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM EMPRESTIMO WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarEmprestimoFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // READ - Listar todos os empréstimos
    public List<Emprestimo> listarTodos() throws SQLException {
        String sql = "SELECT * FROM EMPRESTIMO ORDER BY DATA_EMPRESTIMO DESC";
        List<Emprestimo> emprestimos = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                emprestimos.add(criarEmprestimoFromResultSet(rs));
            }
        }
        return emprestimos;
    }

    // READ - Buscar empréstimos por usuário
    public List<Emprestimo> buscarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM EMPRESTIMO WHERE ID_USUARIO = ? ORDER BY DATA_EMPRESTIMO DESC";
        List<Emprestimo> emprestimos = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    emprestimos.add(criarEmprestimoFromResultSet(rs));
                }
            }
        }
        return emprestimos;
    }

    // READ - Buscar empréstimos por livro
    public List<Emprestimo> buscarPorLivro(int idLivro) throws SQLException {
        String sql = "SELECT * FROM EMPRESTIMO WHERE ID_LIVRO = ? ORDER BY DATA_EMPRESTIMO DESC";
        List<Emprestimo> emprestimos = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idLivro);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    emprestimos.add(criarEmprestimoFromResultSet(rs));
                }
            }
        }
        return emprestimos;
    }

    // READ - Buscar empréstimos pendentes
    public List<Emprestimo> buscarPendentes() throws SQLException {
        String sql = "SELECT * FROM EMPRESTIMO WHERE STATUS = 'PENDENTE' ORDER BY DATA_DEVOLUCAO";
        List<Emprestimo> emprestimos = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                emprestimos.add(criarEmprestimoFromResultSet(rs));
            }
        }
        return emprestimos;
    }

    // READ - Buscar empréstimos vencidos usando view
    public List<Map<String, Object>> buscarEmprestimosVencidos() throws SQLException {
        String sql = "SELECT * FROM EMPRESTIMOS_VENCIDOS ORDER BY DATA_DEVOLUCAO";
        List<Map<String, Object>> emprestimos = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> emprestimo = new HashMap<>();
                emprestimo.put("id_emprestimo", rs.getInt("ID_EMPRESTIMO"));
                emprestimo.put("titulo_livro", rs.getString("TITULO_LIVRO"));
                emprestimo.put("autor_livro", rs.getString("AUTOR_LIVRO"));
                emprestimo.put("nome_usuario", rs.getString("NOME_USUARIO"));
                emprestimo.put("email_usuario", rs.getString("EMAIL_USUARIO"));
                emprestimo.put("telefone", rs.getString("TELEFONE"));
                emprestimo.put("data_emprestimo", rs.getDate("DATA_EMPRESTIMO").toLocalDate());
                emprestimo.put("data_devolucao", rs.getDate("DATA_DEVOLUCAO").toLocalDate());
                emprestimo.put("dias_atraso", rs.getInt("DIAS_ATRASO"));
                emprestimo.put("status", rs.getString("STATUS"));
                emprestimos.add(emprestimo);
            }
        }
        return emprestimos;
    }

    // READ - Buscar histórico de empréstimos por usuário usando view
    public List<Map<String, Object>> buscarHistoricoEmprestimosUsuario(String nomeUsuario) throws SQLException {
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
                    item.put("data_devolucao", rs.getDate("DATA_DEVOLUCAO") != null ? rs.getDate("DATA_DEVOLUCAO").toLocalDate() : null);
                    item.put("status", rs.getString("STATUS"));
                    historico.add(item);
                }
            }
        }
        return historico;
    }

    // UPDATE - Atualizar empréstimo
    public boolean atualizar(Emprestimo emprestimo) throws SQLException {
        String sql = "UPDATE EMPRESTIMO SET ID_LIVRO = ?, ID_USUARIO = ?, ID_FUNCIONARIO = ?, DATA_EMPRESTIMO = ?, DATA_DEVOLUCAO = ?, STATUS = ? WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, emprestimo.getIdLivro());
            stmt.setInt(2, emprestimo.getIdUsuario());
            stmt.setInt(3, emprestimo.getIdFuncionario());
            stmt.setDate(4, Date.valueOf(emprestimo.getDataEmprestimo()));
            stmt.setDate(5, emprestimo.getDataDevolucao() != null ? Date.valueOf(emprestimo.getDataDevolucao()) : null);
            stmt.setString(6, emprestimo.getStatus().toString());
            stmt.setInt(7, emprestimo.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    // UPDATE - Atualizar status do empréstimo
    public boolean atualizarStatus(int id, Emprestimo.StatusEmprestimo status) throws SQLException {
        String sql = "UPDATE EMPRESTIMO SET STATUS = ? WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.toString());
            stmt.setInt(2, id);

            return stmt.executeUpdate() > 0;
        }
    }

    // DELETE - Excluir empréstimo
    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM EMPRESTIMO WHERE ID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    // Método auxiliar para criar objeto Emprestimo a partir do ResultSet
    private Emprestimo criarEmprestimoFromResultSet(ResultSet rs) throws SQLException {
        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setId(rs.getInt("ID"));
        emprestimo.setIdLivro(rs.getInt("ID_LIVRO"));
        emprestimo.setIdUsuario(rs.getInt("ID_USUARIO"));
        emprestimo.setIdFuncionario(rs.getInt("ID_FUNCIONARIO"));
        emprestimo.setDataEmprestimo(rs.getDate("DATA_EMPRESTIMO").toLocalDate());
        Date dataDevolucao = rs.getDate("DATA_DEVOLUCAO");
        emprestimo.setDataDevolucao(dataDevolucao != null ? dataDevolucao.toLocalDate() : null);
        emprestimo.setStatus(rs.getString("STATUS"));
        return emprestimo;
    }

    // Método para verificar se usuário tem empréstimos pendentes
    public boolean usuarioTemEmprestimoPendente(int idUsuario, int idLivro) throws SQLException {
        String sql = "SELECT COUNT(*) FROM EMPRESTIMO WHERE ID_USUARIO = ? AND ID_LIVRO = ? AND STATUS = 'PENDENTE'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idLivro);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Método para contar empréstimos ativos de um usuário
    public int contarEmprestimosAtivosUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT COUNT(*) FROM EMPRESTIMO WHERE ID_USUARIO = ? AND STATUS = 'PENDENTE'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}
