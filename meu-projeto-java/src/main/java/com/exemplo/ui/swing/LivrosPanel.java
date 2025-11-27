package com.exemplo.ui.swing;

import com.exemplo.model.Livro;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

class LivrosPanel extends JPanel {
    private final BibliotecaService service;
    private final DefaultTableModel tableModel;
    private final JTable table;

    LivrosPanel(BibliotecaService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.background());

        tableModel = new DefaultTableModel(new String[]{"ID", "Título", "Autor", "Editora", "Ano", "Disponível"}, 0);
        table = UIUtils.createTable(tableModel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);

        JButton atualizar = UIUtils.primaryButton("Atualizar");
        atualizar.addActionListener(e -> reload());

        JButton adicionar = UIUtils.primaryButton("Adicionar Livro");
        adicionar.addActionListener(e -> abrirFormulario(null));
        
        JButton editar = UIUtils.primaryButton("Editar Selecionado");
        editar.addActionListener(e -> editarSelecionado());

        JButton remover = UIUtils.primaryButton("Excluir Selecionado");
        remover.addActionListener(e -> excluirSelecionado());

        actions.add(atualizar);
        actions.add(adicionar);
        actions.add(editar);
        actions.add(remover);

        add(actions, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    void reload() {
        // Listar TODOS os livros para gestão, não apenas os disponíveis
        List<Livro> livros = service.listarLivros();
        tableModel.setRowCount(0);
        for (Livro livro : livros) {
            tableModel.addRow(new Object[]{
                    livro.getId(),
                    livro.getTitulo(),
                    livro.getAutor(),
                    livro.getEditora(),
                    livro.getAno(),
                    livro.getQuantidadeDisponivel()
            });
        }
    }

    private void abrirFormulario(Livro livro) {
        LivroFormDialog dialog = new LivroFormDialog(SwingUtilities.getWindowAncestor(this), service, livro);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            UIUtils.showInfo(this, livro == null ? "Livro cadastrado com sucesso!" : "Livro atualizado com sucesso!");
            reload();
        }
    }
    
    private void editarSelecionado() {
        int row = table.getSelectedRow();
        if (row == -1) {
            UIUtils.showError(this, "Selecione um livro para editar.");
            return;
        }
        
        int id = (int) tableModel.getValueAt(row, 0);
        Livro livro = service.buscarLivroPorId(id);
        if (livro != null) {
            abrirFormulario(livro);
        } else {
            UIUtils.showError(this, "Erro ao buscar dados do livro.");
        }
    }

    private void excluirSelecionado() {
        int row = table.getSelectedRow();
        if (row == -1) {
            UIUtils.showError(this, "Selecione um livro para excluir.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        String titulo = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Deseja excluir o livro '" + titulo + "'?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (service.excluirLivro(id)) {
                UIUtils.showInfo(this, "Livro excluído.");
                reload();
            } else {
                UIUtils.showError(this, "Não foi possível excluir o livro. Verifique se há empréstimos pendentes.");
            }
        }
    }
}
