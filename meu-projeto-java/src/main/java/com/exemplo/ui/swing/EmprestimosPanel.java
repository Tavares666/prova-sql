package com.exemplo.ui.swing;

import com.exemplo.model.Emprestimo;
import com.exemplo.model.Livro;
import com.exemplo.model.Usuario;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Vector;

class EmprestimosPanel extends JPanel {
    private final BibliotecaService service;
    private final DefaultTableModel pendentesModel;
    private final DefaultTableModel vencidosModel;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Componentes do formulário
    private final JComboBox<ComboItem> comboLivros;
    private final JComboBox<ComboItem> comboUsuarios;

    EmprestimosPanel(BibliotecaService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.background());

        // Inicializar modelos de tabela
        pendentesModel = new DefaultTableModel(new String[]{"ID", "Livro", "Usuário", "Empréstimo", "Devolução"}, 0);
        JTable pendentesTable = UIUtils.createTable(pendentesModel);

        vencidosModel = new DefaultTableModel(new String[]{"ID", "Livro", "Usuário", "Devolução", "Dias atraso"}, 0);
        JTable vencidosTable = UIUtils.createTable(vencidosModel);

        // Painel Superior: Formulário de Registro
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createTitledBorder("Registrar Novo Empréstimo / Devolução"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        comboLivros = new JComboBox<>();
        comboUsuarios = new JComboBox<>();

        // Linha 1: Seleção
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Livro:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(comboLivros, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Usuário:"), gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        formPanel.add(comboUsuarios, gbc);

        // Linha 2: Botões
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);

        JButton btnEmprestar = UIUtils.primaryButton("Registrar Empréstimo");
        btnEmprestar.addActionListener(e -> registrarEmprestimo());

        JButton btnDevolver = UIUtils.primaryButton("Registrar Devolução");
        btnDevolver.addActionListener(e -> registrarDevolucao());

        JButton btnAtualizar = new JButton("Atualizar Listas");
        btnAtualizar.addActionListener(e -> reload());

        btnPanel.add(btnEmprestar);
        btnPanel.add(btnDevolver);
        btnPanel.add(btnAtualizar);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 4;
        gbc.weightx = 1.0;
        formPanel.add(btnPanel, gbc);

        // Painel Central: Abas
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Empréstimos Pendentes", new JScrollPane(pendentesTable));
        tabs.addTab("Empréstimos Vencidos", new JScrollPane(vencidosTable));

        add(formPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    void reload() {
        carregarCombos();
        carregarPendentes();
        carregarVencidos();
    }

    private void carregarCombos() {
        comboLivros.removeAllItems();
        comboUsuarios.removeAllItems();

        // Carregar livros disponíveis
        List<Livro> livros = service.listarLivros(); // Lista todos para devolução poder funcionar tbm, ou idealmente ter combo separado
        // O requisito pede JComboBox para selecionar Livro. 
        // Para emprestar: só disponíveis. Para devolver: qualquer um emprestado.
        // Simplificação: carrega todos os livros no combo.
        for (Livro l : livros) {
            comboLivros.addItem(new ComboItem(l.getId(), l.getTitulo() + " (Disp: " + l.getQuantidadeDisponivel() + ")"));
        }

        List<Usuario> usuarios = service.listarUsuarios();
        for (Usuario u : usuarios) {
            comboUsuarios.addItem(new ComboItem(u.getId(), u.getNome()));
        }
    }

    private void carregarPendentes() {
        pendentesModel.setRowCount(0);
        List<Emprestimo> emprestimos = service.listarEmprestimosPendentes();
        for (Emprestimo emprestimo : emprestimos) {
            // Precisamos dos nomes de livro e usuario, mas o objeto Emprestimo só tem IDs.
            // O ideal seria o DAO retornar DTO ou fazer join.
            // Para ser rápido e não mexer no DAO listarPendentes, vou buscar os nomes (não performático mas funciona para Swing local)
            // OU melhor: a listagem pendente mostra IDs, mas o requisito diz "Nome do Usuário, Título do Livro".
            // O método listarEmprestimosPendentes retorna List<Emprestimo>.
            // Vou usar service.buscarLivroPorId e service.buscarUsuarioPorId cacheando ou chamando direto.
            
            String livroTitulo = "ID " + emprestimo.getIdLivro();
            String usuarioNome = "ID " + emprestimo.getIdUsuario();
            
            Livro l = service.buscarLivroPorId(emprestimo.getIdLivro());
            if (l != null) livroTitulo = l.getTitulo();
            
            Usuario u = service.buscarUsuarioPorId(emprestimo.getIdUsuario());
            if (u != null) usuarioNome = u.getNome();

            pendentesModel.addRow(new Object[]{
                    emprestimo.getId(),
                    livroTitulo,
                    usuarioNome,
                    formatarData(emprestimo.getDataEmprestimo()),
                    formatarData(emprestimo.getDataDevolucao())
            });
        }
    }

    private void carregarVencidos() {
        vencidosModel.setRowCount(0);
        List<Map<String, Object>> vencidos = service.listarEmprestimosVencidos();
        for (Map<String, Object> item : vencidos) {
            vencidosModel.addRow(new Object[]{
                item.get("id_emprestimo"),
                item.get("titulo_livro"),
                item.get("nome_usuario"),
                formatarData((LocalDate) item.get("data_devolucao")),
                item.get("dias_atraso")
            });
        }
    }

    private void registrarEmprestimo() {
        ComboItem livro = (ComboItem) comboLivros.getSelectedItem();
        ComboItem usuario = (ComboItem) comboUsuarios.getSelectedItem();

        if (livro == null || usuario == null) {
            UIUtils.showError(this, "Selecione um livro e um usuário.");
            return;
        }

        String resultado = service.registrarEmprestimo(livro.getId(), usuario.getId());
        UIUtils.showInfo(this, resultado);
        reload();
    }

    private void registrarDevolucao() {
        ComboItem livro = (ComboItem) comboLivros.getSelectedItem();
        ComboItem usuario = (ComboItem) comboUsuarios.getSelectedItem();

        if (livro == null || usuario == null) {
            UIUtils.showError(this, "Selecione o livro e o usuário da devolução.");
            return;
        }

        String resultado = service.registrarDevolucao(livro.getId(), usuario.getId());
        UIUtils.showInfo(this, resultado);
        reload();
    }

    private String formatarData(LocalDate data) {
        return data == null ? "-" : data.format(formatter);
    }

    // Classe auxiliar para ComboBox
    private static class ComboItem {
        private final int id;
        private final String label;

        public ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
