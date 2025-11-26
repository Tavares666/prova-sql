package com.exemplo.ui.swing;

import com.exemplo.model.Livro;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import java.awt.*;

public class LivroFormDialog extends JDialog {
    private final JTextField tituloField = new JTextField(25);
    private final JTextField autorField = new JTextField(25);
    private final JTextField editoraField = new JTextField(20);
    private final JTextField generoField = new JTextField(15);
    private final JTextField anoField = new JTextField(6);
    private final JTextField isbnField = new JTextField(15);
    private final JTextField quantidadeField = new JTextField(4);
    private boolean saved;
    private Livro livroEdicao;

    public LivroFormDialog(Window owner, BibliotecaService service) {
        this(owner, service, null);
    }

    public LivroFormDialog(Window owner, BibliotecaService service, Livro livro) {
        super(owner, livro == null ? "Cadastrar Livro" : "Editar Livro", ModalityType.APPLICATION_MODAL);
        this.livroEdicao = livro;
        buildUI(service);
        if (livro != null) {
            preencherCampos(livro);
        }
    }

    private void buildUI(BibliotecaService service) {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        addField(form, gbc, "Título", tituloField);
        addField(form, gbc, "Autor", autorField);
        addField(form, gbc, "Editora", editoraField);
        addField(form, gbc, "Gênero", generoField);
        addField(form, gbc, "Ano", anoField);
        addField(form, gbc, "ISBN", isbnField);
        addField(form, gbc, "Quantidade", quantidadeField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dispose());
        JButton salvar = UIUtils.primaryButton("Salvar");
        salvar.addActionListener(e -> salvar(service));
        buttons.add(cancelar);
        buttons.add(salvar);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void addField(JPanel panel, GridBagConstraints gbc, String label, JTextField field) {
        gbc.gridx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
        gbc.gridy++;
    }

    private void preencherCampos(Livro livro) {
        tituloField.setText(livro.getTitulo());
        autorField.setText(livro.getAutor());
        editoraField.setText(livro.getEditora());
        generoField.setText(livro.getGenero());
        anoField.setText(String.valueOf(livro.getAno()));
        isbnField.setText(livro.getIsbn());
        quantidadeField.setText(String.valueOf(livro.getQuantidadeDisponivel()));
    }

    private void salvar(BibliotecaService service) {
        try {
            int ano = Integer.parseInt(anoField.getText().trim());
            int quantidade = Integer.parseInt(quantidadeField.getText().trim());

            boolean ok;
            if (livroEdicao == null) {
                ok = service.cadastrarLivro(
                        tituloField.getText(),
                        autorField.getText(),
                        editoraField.getText(),
                        generoField.getText(),
                        ano,
                        isbnField.getText(),
                        quantidade
                );
            } else {
                ok = service.atualizarLivro(
                        livroEdicao.getId(),
                        tituloField.getText(),
                        autorField.getText(),
                        editoraField.getText(),
                        generoField.getText(),
                        ano,
                        isbnField.getText(),
                        quantidade
                );
            }

            if (ok) {
                saved = true;
                dispose();
            } else {
                UIUtils.showError(this, "Não foi possível salvar o livro. Verifique os dados.");
            }
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Ano e quantidade precisam ser números válidos.");
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
