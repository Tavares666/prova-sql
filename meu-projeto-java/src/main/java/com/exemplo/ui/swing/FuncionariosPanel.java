package com.exemplo.ui.swing;

import com.exemplo.model.Funcionario;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

class FuncionariosPanel extends JPanel {
    private final BibliotecaService service;
    private final DefaultTableModel model;
    private final JTable table;

    FuncionariosPanel(BibliotecaService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.background());

        model = new DefaultTableModel(new String[]{"ID", "Nome", "Cargo", "Login"}, 0);
        table = UIUtils.createTable(model);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);

        JButton atualizar = UIUtils.primaryButton("Atualizar");
        atualizar.addActionListener(e -> reload());

        JButton adicionar = UIUtils.primaryButton("Novo Funcionário");
        adicionar.addActionListener(e -> abrirCadastro(null));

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
        model.setRowCount(0);
        List<Funcionario> funcionarios = service.listarFuncionarios();
        for (Funcionario funcionario : funcionarios) {
            model.addRow(new Object[]{
                    funcionario.getId(),
                    funcionario.getNome(),
                    funcionario.getCargo(),
                    funcionario.getLogin()
            });
        }
    }

    private void abrirCadastro(Funcionario funcionario) {
        CadastroFuncionarioDialog dialog = new CadastroFuncionarioDialog(SwingUtilities.getWindowAncestor(this), service, funcionario);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            UIUtils.showInfo(this, funcionario == null ? "Funcionário cadastrado com sucesso!" : "Funcionário atualizado com sucesso!");
            reload();
        }
    }

    private void editarSelecionado() {
        int row = table.getSelectedRow();
        if (row == -1) {
            UIUtils.showError(this, "Selecione um funcionário para editar.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        Funcionario f = service.buscarFuncionarioPorId(id);
        if (f != null) {
            abrirCadastro(f);
        }
    }

    private void excluirSelecionado() {
        int row = table.getSelectedRow();
        if (row == -1) {
            UIUtils.showError(this, "Selecione um funcionário para excluir.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String nome = (String) model.getValueAt(row, 1);

        if (service.getFuncionarioLogado() != null && service.getFuncionarioLogado().getId() == id) {
            UIUtils.showError(this, "Você não pode excluir o funcionário atualmente logado.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Deseja excluir o funcionário " + nome + "?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (service.excluirFuncionario(id)) {
                UIUtils.showInfo(this, "Funcionário excluído.");
                reload();
            } else {
                UIUtils.showError(this, "Não foi possível excluir o funcionário.");
            }
        }
    }
}




