package com.exemplo.util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {

    public static void setupDatabase() {
        try {
            // Tentar conectar ao banco de dados
            Connection conn = DatabaseConnection.getConnection();

            // Verificar se as tabelas já existem
            if (!tabelasExistem(conn)) {
                System.out.println("Configurando banco de dados pela primeira vez...");

                // Executar o script de setup
                executarScriptSQL("setup_biblioteca.sql");

                System.out.println("Banco de dados configurado com sucesso!");
            } else {
                System.out.println("Banco de dados já está configurado.");
            }

        } catch (SQLException e) {
            System.err.println("Erro ao configurar banco de dados: " + e.getMessage());
            System.err.println("Verifique se:");
            System.err.println("1. O MySQL está rodando");
            System.err.println("2. O banco 'biblioteca' existe");
            System.err.println("3. As credenciais de conexão estão corretas");
            throw new RuntimeException("Falha na configuração do banco de dados", e);
        }
    }

    private static boolean tabelasExistem(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            // Verificar se a tabela LIVRO existe
            stmt.executeQuery("SELECT 1 FROM LIVRO LIMIT 1");
            return true;
        } catch (SQLException e) {
            // Se der erro, significa que a tabela não existe
            return false;
        }
    }

    private static void executarScriptSQL(String nomeArquivo) {
        String caminhoArquivo = "setup_biblioteca.sql";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             BufferedReader reader = new BufferedReader(new FileReader(caminhoArquivo))) {

            StringBuilder sqlBuffer = new StringBuilder();
            String linha;

            while ((linha = reader.readLine()) != null) {
                linha = linha.trim();

                // Ignorar comentários e linhas vazias
                if (linha.isEmpty() || linha.startsWith("--")) {
                    continue;
                }

                sqlBuffer.append(linha).append(" ");

                // Se encontrar DELIMITER ou fim de comando, executar
                if (linha.endsWith(";") && !linha.toUpperCase().contains("DELIMITER")) {
                    String sql = sqlBuffer.toString().trim();

                    // Remover o ponto e vírgula final para comandos que não precisam
                    if (!sql.toUpperCase().startsWith("DELIMITER")) {
                        sql = sql.substring(0, sql.length() - 1);
                    }

                    try {
                        stmt.execute(sql);
                    } catch (SQLException e) {
                        // Ignorar erros de "já existe" para tabelas, views, etc.
                        if (!e.getMessage().contains("already exists") &&
                            !e.getMessage().contains("Duplicate entry") &&
                            !e.getMessage().contains("PROCEDURE .* already exists")) {
                            System.err.println("Erro ao executar SQL: " + sql);
                            System.err.println("Erro: " + e.getMessage());
                        }
                    }

                    sqlBuffer.setLength(0);
                }
            }

        } catch (IOException | SQLException e) {
            System.err.println("Erro ao executar script SQL: " + e.getMessage());
            throw new RuntimeException("Falha ao executar script de configuração", e);
        }
    }

    // Método para executar script SQL linha por linha (mais simples)
    public static void executarScriptSimples(String nomeArquivo) {
        try (Connection conn = DatabaseConnection.getConnection();
             BufferedReader reader = new BufferedReader(new FileReader(nomeArquivo))) {

            String linha;
            StringBuilder comandoAtual = new StringBuilder();

            while ((linha = reader.readLine()) != null) {
                linha = linha.trim();

                // Ignorar comentários
                if (linha.startsWith("--") || linha.isEmpty()) {
                    continue;
                }

                comandoAtual.append(linha);

                // Se a linha termina com ponto e vírgula, executar o comando
                if (linha.endsWith(";")) {
                    String sql = comandoAtual.toString();

                    // Remover o ponto e vírgula
                    sql = sql.substring(0, sql.length() - 1);

                    try (Statement stmt = conn.createStatement()) {
                        stmt.execute(sql);
                    } catch (SQLException e) {
                        // Ignorar alguns tipos de erro comuns
                        String erro = e.getMessage().toLowerCase();
                        if (!erro.contains("already exists") &&
                            !erro.contains("duplicate entry") &&
                            !erro.contains("procedure") &&
                            !erro.contains("trigger")) {
                            System.err.println("Erro SQL: " + e.getMessage());
                            System.err.println("Comando: " + sql);
                        }
                    }

                    comandoAtual.setLength(0);
                } else {
                    comandoAtual.append(" ");
                }
            }

        } catch (IOException | SQLException e) {
            System.err.println("Erro ao executar script: " + e.getMessage());
        }
    }
}
