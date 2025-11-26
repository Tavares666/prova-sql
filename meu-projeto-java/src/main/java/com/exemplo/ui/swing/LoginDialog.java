package com.exemplo.ui.swing;

import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    private final JTextField loginField = new JTextField(20);
    private final JPasswordField senhaField = new JPasswordField(20);
    private boolean authenticated;

    public LoginDialog(Window owner, BibliotecaService service) {
        super(owner, "Login do Funcionário", ModalityType.APPLICATION_MODAL);
        buildUI(service);
    }

    private void buildUI(BibliotecaService service) {
        JPanel content = new JPanel();
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Acesse o sistema");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        content.add(title);
        content.add(buildField("Login", loginField));
        content.add(Box.createVerticalStrut(12));
        content.add(buildField("Senha", senhaField));
        content.add(Box.createVerticalStrut(20));

        JButton entrar = UIUtils.primaryButton("Entrar");
        entrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        entrar.addActionListener(e -> autenticar(service));
        content.add(entrar);

        getRootPane().setDefaultButton(entrar);
        setContentPane(content);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private JPanel buildField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(jLabel.getFont().deriveFont(Font.BOLD, 13f));
        panel.add(jLabel, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void autenticar(BibliotecaService service) {
        String login = loginField.getText().trim();
        String senha = String.valueOf(senhaField.getPassword());

        if (service.fazerLogin(login, senha)) {
            authenticated = true;
            dispose();
        } else {
            UIUtils.showError(this, "Login ou senha inválidos.");
        }
    }

    public boolean isAuthenticated() {
        return authenticated;
    }
}




