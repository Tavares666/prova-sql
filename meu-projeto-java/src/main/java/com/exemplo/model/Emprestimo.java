package com.exemplo.model;

import java.time.LocalDate;
import java.util.Objects;

public class Emprestimo {
    private int id;
    private int idLivro;
    private int idUsuario;
    private int idFuncionario;
    private LocalDate dataEmprestimo;
    private LocalDate dataDevolucao;
    private StatusEmprestimo status;

    // Enum para status
    public enum StatusEmprestimo {
        PENDENTE, DEVOLVIDO, VENCIDO
    }

    // Construtores
    public Emprestimo() {}

    public Emprestimo(int idLivro, int idUsuario, int idFuncionario, LocalDate dataEmprestimo, LocalDate dataDevolucao, StatusEmprestimo status) {
        this.idLivro = idLivro;
        this.idUsuario = idUsuario;
        this.idFuncionario = idFuncionario;
        this.dataEmprestimo = dataEmprestimo;
        this.dataDevolucao = dataDevolucao;
        this.status = status;
    }

    public Emprestimo(int id, int idLivro, int idUsuario, int idFuncionario, LocalDate dataEmprestimo, LocalDate dataDevolucao, StatusEmprestimo status) {
        this.id = id;
        this.idLivro = idLivro;
        this.idUsuario = idUsuario;
        this.idFuncionario = idFuncionario;
        this.dataEmprestimo = dataEmprestimo;
        this.dataDevolucao = dataDevolucao;
        this.status = status;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdLivro() {
        return idLivro;
    }

    public void setIdLivro(int idLivro) {
        this.idLivro = idLivro;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(int idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public void setDataEmprestimo(LocalDate dataEmprestimo) {
        this.dataEmprestimo = dataEmprestimo;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public void setStatus(StatusEmprestimo status) {
        this.status = status;
    }

    public void setStatus(String status) {
        if (status != null) {
            this.status = StatusEmprestimo.valueOf(status.toUpperCase());
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Emprestimo that = (Emprestimo) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Emprestimo{" +
                "id=" + id +
                ", idLivro=" + idLivro +
                ", idUsuario=" + idUsuario +
                ", idFuncionario=" + idFuncionario +
                ", dataEmprestimo=" + dataEmprestimo +
                ", dataDevolucao=" + dataDevolucao +
                ", status=" + status +
                '}';
    }
}
