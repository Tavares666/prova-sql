package com.exemplo.dao;

import com.exemplo.model.Auditoria;
import com.exemplo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditoriaDAO {

    public List<Auditoria> listarTodos() throws SQLException {
        String sql = "SELECT * FROM AUDITORIA ORDER BY DATA_HORA DESC";
        List<Auditoria> registros = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Auditoria auditoria = new Auditoria();
                auditoria.setId(rs.getInt("ID"));
                auditoria.setTabela(rs.getString("TABELA"));
                auditoria.setOperacao(rs.getString("OPERACAO"));
                auditoria.setIdRegistro(rs.getInt("ID_REGISTRO"));
                
                int idFunc = rs.getInt("ID_FUNCIONARIO");
                if (!rs.wasNull()) {
                    auditoria.setIdFuncionario(idFunc);
                }
                
                Timestamp ts = rs.getTimestamp("DATA_HORA");
                if (ts != null) {
                    auditoria.setDataHora(ts.toLocalDateTime());
                }
                
                auditoria.setDetalhes(rs.getString("DETALHES"));
                registros.add(auditoria);
            }
        }
        return registros;
    }
}
