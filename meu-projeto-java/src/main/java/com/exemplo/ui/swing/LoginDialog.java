package com.exemplo.ui.swing;

import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    private final JTextField loginField = new JTextField(20);
    private final JPasswordField senhaField = new JPasswordField(20);
    private final JRadioButton radioFuncionario = new JRadioButton("Funcionário");
    private final JRadioButton radioUsuario = new JRadioButton("Usuário (Leitor)");
    private boolean authenticated;

    public LoginDialog(Window owner, BibliotecaService service) {
        super(owner, "Login", ModalityType.APPLICATION_MODAL);
        buildUI(service);
    }

    private void buildUI(BibliotecaService service) {
        JPanel content = new JPanel();
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("GERENCIADOR DE BIBLIOTECA");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        content.add(title);
        
        // Seletor de Tipo de Acesso (Radio Buttons)
        ButtonGroup group = new ButtonGroup();
        group.add(radioFuncionario);
        group.add(radioUsuario);
        radioFuncionario.setSelected(true); // Default

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        radioPanel.add(radioFuncionario);
        radioPanel.add(radioUsuario);
        radioPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        content.add(new JLabel("Tipo de Acesso:")); // Label explicativo opcional
        content.add(Box.createVerticalStrut(5));
        content.add(radioPanel);
        content.add(Box.createVerticalStrut(12));
        
        content.add(buildField("Login / Email", loginField));
        content.add(Box.createVerticalStrut(12));
        content.add(buildField("Senha", senhaField));
        content.add(Box.createVerticalStrut(20));

        JButton entrar = UIUtils.primaryButton("Entrar");
        entrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        entrar.addActionListener(e -> autenticar(service));
        content.add(entrar);

        content.add(Box.createVerticalStrut(12));

        JButton cadastrar = new JButton("Cadastrar-se");
        cadastrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        cadastrar.addActionListener(e -> abrirCadastro(service));
        content.add(cadastrar);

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
        boolean isFuncionario = radioFuncionario.isSelected();
        String tipo = isFuncionario ? "Funcionário" : "Usuário";

        boolean sucesso = false;
        if (isFuncionario) {
            sucesso = service.fazerLogin(login, senha);
        } else {
            sucesso = service.fazerLoginCliente(login, senha);
        }

        if (sucesso) {
            authenticated = true;
            dispose();
        } else {
            UIUtils.showError(this, "Login ou senha inválidos para " + tipo + ".");
        }
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    private void abrirCadastro(BibliotecaService service) {
        if (radioFuncionario.isSelected()) {
            CadastroFuncionarioDialog dialog = new CadastroFuncionarioDialog(this, service);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                UIUtils.showInfo(this, "Funcionário cadastrado! Faça login.");
            }
        } else {
            CadastroUsuarioDialog dialog = new CadastroUsuarioDialog(this, service);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                UIUtils.showInfo(this, "Usuário cadastrado! Faça login.");
            }
        }
    }
}




