package com.exemplo.ui.swing;

import com.exemplo.model.Livro;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

class ConsultasPanel extends JPanel {
    private final BibliotecaService service;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Tabelas
    private final DefaultTableModel livrosDispModel;
    private final DefaultTableModel historicoModel;
    private final DefaultTableModel vencidosModel;

    // Campos de filtro
    private final JTextField usuarioBuscaField = new JTextField(20);

    ConsultasPanel(BibliotecaService service) {
        this.service = service;
        setLayout(new BorderLayout());
        setBackground(UIUtils.background());

        JTabbedPane tabs = new JTabbedPane();

        // Aba 1: Livros Disponíveis
        livrosDispModel = new DefaultTableModel(new String[]{"ID", "Título", "Autor", "Editora", "Gênero", "Disponível"}, 0);
        JPanel panelLivros = createTablePanel(livrosDispModel, e -> carregarLivrosDisponiveis());
        tabs.addTab("Livros Disponíveis", panelLivros);

        // Aba 2: Histórico do Usuário
        historicoModel = new DefaultTableModel(new String[]{"Livro", "Usuário", "Data Emp.", "Data Dev.", "Status", "Func."}, 0);
        JPanel panelHistorico = createHistoricoPanel();
        tabs.addTab("Histórico do Usuário", panelHistorico);

        // Aba 3: Empréstimos Vencidos
        vencidosModel = new DefaultTableModel(new String[]{"Empréstimo ID", "Livro", "Usuário", "Email", "Vencimento", "Dias Atraso"}, 0);
        JPanel panelVencidos = createTablePanel(vencidosModel, e -> carregarVencidos());
        tabs.addTab("Empréstimos Vencidos", panelVencidos);

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createTablePanel(DefaultTableModel model, java.awt.event.ActionListener refreshAction) {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JTable table = UIUtils.createTable(model);
        
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        JButton btn = UIUtils.primaryButton("Atualizar Consulta");
        btn.addActionListener(refreshAction);
        top.add(btn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHistoricoPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JTable table = UIUtils.createTable(historicoModel);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        
        top.add(new JLabel("Nome do Usuário:"));
        top.add(usuarioBuscaField);
        
        JButton btn = UIUtils.primaryButton("Buscar Histórico");
        btn.addActionListener(e -> carregarHistorico());
        top.add(btn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    void reloadAll() {
        carregarLivrosDisponiveis();
        carregarVencidos();
        // Histórico não carrega automático pois precisa de input
    }

    private void carregarLivrosDisponiveis() {
        livrosDispModel.setRowCount(0);
        List<Livro> livros = service.listarLivrosDisponiveisView();
        for (Livro l : livros) {
            livrosDispModel.addRow(new Object[]{
                l.getId(), l.getTitulo(), l.getAutor(), l.getEditora(), l.getGenero(), l.getQuantidadeDisponivel()
            });
        }
    }

    private void carregarVencidos() {
        vencidosModel.setRowCount(0);
        List<Map<String, Object>> lista = service.listarEmprestimosVencidosView();
        for (Map<String, Object> m : lista) {
            vencidosModel.addRow(new Object[]{
                m.get("id_emprestimo"),
                m.get("titulo_livro"),
                m.get("nome_usuario"),
                m.get("email_usuario"),
                formatarData((LocalDate) m.get("data_devolucao")),
                m.get("dias_atraso")
            });
        }
    }

    private void carregarHistorico() {
        historicoModel.setRowCount(0);
        String nome = usuarioBuscaField.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite parte do nome do usuário.");
            return;
        }

        List<Map<String, Object>> lista = service.buscarHistoricoEmprestimosUsuario(nome);
        for (Map<String, Object> m : lista) {
            historicoModel.addRow(new Object[]{
                m.get("titulo_livro"),
                m.get("nome_usuario"),
                formatarData((LocalDate) m.get("data_emprestimo")),
                formatarData((LocalDate) m.get("data_devolucao")),
                m.get("status"),
                m.get("funcionario_registro")
            });
        }
        
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum registro encontrado para '" + nome + "'.");
        }
    }

    private String formatarData(LocalDate d) {
        return d == null ? "-" : d.format(formatter);
    }
}
