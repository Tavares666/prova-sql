package com.exemplo.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Compra {
    private int id;
    private int idUsuario;
    private int idLivro;
    private LocalDate dataCompra;
    private BigDecimal valor;
    private String status;
    private Livro livro;

    public Compra() {
    }

    public Compra(int idUsuario, int idLivro, LocalDate dataCompra, BigDecimal valor, String status) {
        this.idUsuario = idUsuario;
        this.idLivro = idLivro;
        this.dataCompra = dataCompra;
        this.valor = valor;
        this.status = status;
    }

    public Compra(int id, int idUsuario, int idLivro, LocalDate dataCompra, BigDecimal valor, String status) {
        this(idUsuario, idLivro, dataCompra, valor, status);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdLivro() {
        return idLivro;
    }

    public void setIdLivro(int idLivro) {
        this.idLivro = idLivro;
    }

    public LocalDate getDataCompra() {
        return dataCompra;
    }

    public void setDataCompra(LocalDate dataCompra) {
        this.dataCompra = dataCompra;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Livro getLivro() {
        return livro;
    }

    public void setLivro(Livro livro) {
        this.livro = livro;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Compra compra = (Compra) o;
        return id == compra.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Compra{" +
                "id=" + id +
                ", idUsuario=" + idUsuario +
                ", idLivro=" + idLivro +
                ", dataCompra=" + dataCompra +
                ", valor=" + valor +
                ", status='" + status + '\'' +
                '}';
    }
}




