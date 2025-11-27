package com.exemplo.ui.swing;

import com.exemplo.model.Usuario;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

class UsuariosPanel extends JPanel {
    private final BibliotecaService service;
    private final DefaultTableModel model;
    private final JTable table;

    UsuariosPanel(BibliotecaService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.background());

        model = new DefaultTableModel(new String[]{"ID", "Nome", "Email", "CPF", "Telefone"}, 0);
        table = UIUtils.createTable(model);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);

        JButton atualizar = UIUtils.primaryButton("Atualizar");
        atualizar.addActionListener(e -> reload());

        JButton adicionar = UIUtils.primaryButton("Novo Usuário");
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
        List<Usuario> usuarios = service.listarUsuarios();
        for (Usuario usuario : usuarios) {
            model.addRow(new Object[]{
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getEmail(),
                    usuario.getCpf(),
                    usuario.getTelefone()
            });
        }
    }

    private void abrirCadastro(Usuario usuario) {
        CadastroUsuarioDialog dialog = new CadastroUsuarioDialog(SwingUtilities.getWindowAncestor(this), service, usuario);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            UIUtils.showInfo(this, usuario == null ? "Usuário cadastrado com sucesso!" : "Usuário atualizado com sucesso!");
            reload();
        }
    }
    
    private void editarSelecionado() {
        int row = table.getSelectedRow();
        if (row == -1) {
            UIUtils.showError(this, "Selecione um usuário para editar.");
            return;
        }
        
        int id = (int) model.getValueAt(row, 0);
        Usuario u = service.buscarUsuarioPorId(id);
        if (u != null) {
            abrirCadastro(u);
        }
    }

    private void excluirSelecionado() {
        int row = table.getSelectedRow();
        if (row == -1) {
            UIUtils.showError(this, "Selecione um usuário para excluir.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String nome = (String) model.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o usuário " + nome + "?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (service.excluirUsuario(id)) {
                UIUtils.showInfo(this, "Usuário excluído.");
                reload();
            } else {
                UIUtils.showError(this, "Não foi possível excluir o usuário. Verifique pendências.");
            }
        }
    }
}




