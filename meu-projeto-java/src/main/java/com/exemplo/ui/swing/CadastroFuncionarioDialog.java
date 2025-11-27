package com.exemplo.ui.swing;

import com.exemplo.model.Funcionario;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import java.awt.*;

class CadastroFuncionarioDialog extends JDialog {
    private final JTextField nomeField = new JTextField(25);
    private final JTextField cargoField = new JTextField(20);
    private final JTextField loginField = new JTextField(15);
    private final JPasswordField senhaField = new JPasswordField(15);
    private boolean saved;
    private Funcionario funcionarioEdicao;

    CadastroFuncionarioDialog(Window owner, BibliotecaService service) {
        this(owner, service, null);
    }

    CadastroFuncionarioDialog(Window owner, BibliotecaService service, Funcionario funcionario) {
        super(owner, funcionario == null ? "Cadastrar Funcionário" : "Editar Funcionário", ModalityType.APPLICATION_MODAL);
        this.funcionarioEdicao = funcionario;
        setContentPane(buildContent(service));
        if (funcionario != null) {
            preencherCampos(funcionario);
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
        addField(form, gbc, "Cargo", cargoField);
        addField(form, gbc, "Login", loginField);
        addField(form, gbc, "Senha (deixe vazio para manter)", senhaField);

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

    private void addField(JPanel panel, GridBagConstraints gbc, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
        gbc.gridy++;
    }

    private void preencherCampos(Funcionario funcionario) {
        nomeField.setText(funcionario.getNome());
        cargoField.setText(funcionario.getCargo());
        loginField.setText(funcionario.getLogin());
        // Senha não preenchemos por segurança e hash
    }

    private void salvar(BibliotecaService service) {
        String senha = String.valueOf(senhaField.getPassword());
        
        boolean ok;
        if (funcionarioEdicao == null) {
            if (service.isUsuarioLogado()) {
                ok = service.cadastrarFuncionario(
                        nomeField.getText(),
                        cargoField.getText(),
                        loginField.getText(),
                        senha
                );
            } else {
                ok = service.autoCadastroFuncionario(
                        nomeField.getText(),
                        cargoField.getText(),
                        loginField.getText(),
                        senha
                );
            }
        } else {
            ok = service.atualizarFuncionario(
                    funcionarioEdicao.getId(),
                    nomeField.getText(),
                    cargoField.getText(),
                    loginField.getText(),
                    senha // Service lida com senha vazia mantendo a anterior
            );
        }

        if (ok) {
            saved = true;
            dispose();
        } else {
            UIUtils.showError(this, "Não foi possível salvar o funcionário. Verifique os dados.");
        }
    }

    boolean isSaved() {
        return saved;
    }
}
