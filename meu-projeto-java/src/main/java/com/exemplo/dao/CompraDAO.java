package com.exemplo.dao;

import com.exemplo.model.Compra;
import com.exemplo.model.Livro;
import com.exemplo.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CompraDAO {

    public List<Compra> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = """
                SELECT c.ID,
                       c.ID_USUARIO,
                       c.ID_LIVRO,
                       c.DATA_COMPRA,
                       c.VALOR,
                       c.STATUS,
                       l.ID             AS LIVRO_ID,
                       l.TITULO         AS LIVRO_TITULO,
                       l.AUTOR          AS LIVRO_AUTOR,
                       l.EDITORA        AS LIVRO_EDITORA,
                       l.GENERO         AS LIVRO_GENERO,
                       l.ANO            AS LIVRO_ANO,
                       l.ISBN           AS LIVRO_ISBN,
                       l.QUANTIDADE_DISPONIVEL
                  FROM COMPRA c
                  JOIN LIVRO l ON l.ID = c.ID_LIVRO
                 WHERE c.ID_USUARIO = ?
              ORDER BY c.DATA_COMPRA DESC, c.ID DESC
                """;

        List<Compra> compras = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    compras.add(criarCompraComLivro(rs));
                }
            }
        }
        return compras;
    }

    public boolean inserir(Compra compra) throws SQLException {
        String sql = "INSERT INTO COMPRA (ID_USUARIO, ID_LIVRO, DATA_COMPRA, VALOR, STATUS) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, compra.getIdUsuario());
            stmt.setInt(2, compra.getIdLivro());
            LocalDate data = compra.getDataCompra() != null ? compra.getDataCompra() : LocalDate.now();
            stmt.setDate(3, Date.valueOf(data));
            stmt.setBigDecimal(4, compra.getValor());
            stmt.setString(5, compra.getStatus());

            int linhas = stmt.executeUpdate();

            if (linhas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        compra.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    private Compra criarCompraComLivro(ResultSet rs) throws SQLException {
        Compra compra = new Compra();
        compra.setId(rs.getInt("ID"));
        compra.setIdUsuario(rs.getInt("ID_USUARIO"));
        compra.setIdLivro(rs.getInt("ID_LIVRO"));
        Date dataCompra = rs.getDate("DATA_COMPRA");
        compra.setDataCompra(dataCompra != null ? dataCompra.toLocalDate() : null);
        compra.setValor(rs.getBigDecimal("VALOR"));
        compra.setStatus(rs.getString("STATUS"));

        Livro livro = new Livro();
        livro.setId(rs.getInt("LIVRO_ID"));
        livro.setTitulo(rs.getString("LIVRO_TITULO"));
        livro.setAutor(rs.getString("LIVRO_AUTOR"));
        livro.setEditora(rs.getString("LIVRO_EDITORA"));
        livro.setGenero(rs.getString("LIVRO_GENERO"));
        livro.setAno(rs.getInt("LIVRO_ANO"));
        livro.setIsbn(rs.getString("LIVRO_ISBN"));
        livro.setQuantidadeDisponivel(rs.getInt("QUANTIDADE_DISPONIVEL"));
        compra.setLivro(livro);

        return compra;
    }
}




