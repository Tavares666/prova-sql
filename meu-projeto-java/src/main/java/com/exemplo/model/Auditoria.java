package com.exemplo.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Auditoria {
    private int id;
    private String tabela;
    private String operacao;
    private int idRegistro;
    private Integer idFuncionario; // Nullable
    private LocalDateTime dataHora;
    private String detalhes;

    // Construtores
    public Auditoria() {}

    public Auditoria(String tabela, String operacao, int idRegistro, Integer idFuncionario, String detalhes) {
        this.tabela = tabela;
        this.operacao = operacao;
        this.idRegistro = idRegistro;
        this.idFuncionario = idFuncionario;
        this.detalhes = detalhes;
    }

    public Auditoria(int id, String tabela, String operacao, int idRegistro, Integer idFuncionario, LocalDateTime dataHora, String detalhes) {
        this.id = id;
        this.tabela = tabela;
        this.operacao = operacao;
        this.idRegistro = idRegistro;
        this.idFuncionario = idFuncionario;
        this.dataHora = dataHora;
        this.detalhes = detalhes;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTabela() {
        return tabela;
    }

    public void setTabela(String tabela) {
        this.tabela = tabela;
    }

    public String getOperacao() {
        return operacao;
    }

    public void setOperacao(String operacao) {
        this.operacao = operacao;
    }

    public int getIdRegistro() {
        return idRegistro;
    }

    public void setIdRegistro(int idRegistro) {
        this.idRegistro = idRegistro;
    }

    public Integer getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(Integer idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getDetalhes() {
        return detalhes;
    }

    public void setDetalhes(String detalhes) {
        this.detalhes = detalhes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Auditoria auditoria = (Auditoria) o;
        return id == auditoria.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Auditoria{" +
                "id=" + id +
                ", tabela='" + tabela + '\'' +
                ", operacao='" + operacao + '\'' +
                ", idRegistro=" + idRegistro +
                ", idFuncionario=" + idFuncionario +
                ", dataHora=" + dataHora +
                ", detalhes='" + detalhes + '\'' +
                '}';
    }
}
