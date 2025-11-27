package com.exemplo.ui.swing;

import com.exemplo.model.Usuario;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import java.awt.*;

class CadastroUsuarioDialog extends JDialog {
    private final JTextField nomeField = new JTextField(25);
    private final JTextField emailField = new JTextField(25);
    private final JTextField cpfField = new JTextField(18);
    private final JTextField telefoneField = new JTextField(18);
    private final JPasswordField senhaField = new JPasswordField(15);
    private boolean saved;
    private Usuario usuarioEdicao;

    CadastroUsuarioDialog(Window owner, BibliotecaService service) {
        this(owner, service, null);
    }

    CadastroUsuarioDialog(Window owner, BibliotecaService service, Usuario usuario) {
        super(owner, usuario == null ? "Cadastrar Usuário" : "Editar Usuário", ModalityType.APPLICATION_MODAL);
        this.usuarioEdicao = usuario;
        setContentPane(buildContent(service));
        if (usuario != null) {
            preencherCampos(usuario);
        }
        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel buildContent(BibliotecaService service) {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        addField(form, gbc, "Nome completo", nomeField);
        addField(form, gbc, "Email", emailField);
        addField(form, gbc, "CPF (000.000.000-00)", cpfField);
        addField(form, gbc, "Telefone", telefoneField);
        
        // Só mostra senha se for novo usuário
        if (usuarioEdicao == null) {
            addField(form, gbc, "Senha", senhaField);
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dispose());
        JButton salvar = UIUtils.primaryButton("Salvar");
        salvar.addActionListener(e -> salvar(service));
        buttons.add(cancelar);
        buttons.add(salvar);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 12, 20));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        return content;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
        gbc.gridy++;
    }

    private void preencherCampos(Usuario usuario) {
        nomeField.setText(usuario.getNome());
        emailField.setText(usuario.getEmail());
        cpfField.setText(usuario.getCpf());
        telefoneField.setText(usuario.getTelefone());
        // CPF e Email não deveriam mudar se forem chaves lógicas, mas o service valida duplicidade.
    }

    private void salvar(BibliotecaService service) {
        boolean ok;
        String senha = String.valueOf(senhaField.getPassword());

        if (usuarioEdicao == null) {
            ok = service.cadastrarUsuario(
                    nomeField.getText(),
                    emailField.getText(),
                    cpfField.getText(),
                    telefoneField.getText(),
                    senha
            );
        } else {
            ok = service.atualizarUsuario(
                    usuarioEdicao.getId(),
                    nomeField.getText(),
                    emailField.getText(),
                    cpfField.getText(),
                    telefoneField.getText()
            );
        }

        if (ok) {
            saved = true;
            dispose();
        } else {
            UIUtils.showError(this, "Não foi possível salvar o usuário. Verifique os dados.");
        }
    }

    boolean isSaved() {
        return saved;
    }
}
