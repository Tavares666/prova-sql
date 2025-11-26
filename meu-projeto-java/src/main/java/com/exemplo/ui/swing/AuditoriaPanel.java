package com.exemplo.ui.swing;

import com.exemplo.model.Auditoria;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

class AuditoriaPanel extends JPanel {
    private final BibliotecaService service;
    private final DefaultTableModel model;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    AuditoriaPanel(BibliotecaService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.background());

        // Colunas da auditoria
        model = new DefaultTableModel(new String[]{"ID", "Data/Hora", "Tabela", "Operação", "Func. ID", "Detalhes"}, 0);
        JTable table = UIUtils.createTable(model);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);

        JButton atualizar = UIUtils.primaryButton("Atualizar");
        atualizar.addActionListener(e -> reload());

        actions.add(atualizar);

        add(actions, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    void reload() {
        model.setRowCount(0);
        List<Auditoria> registros = service.listarAuditoria();
        for (Auditoria aud : registros) {
            model.addRow(new Object[]{
                    aud.getId(),
                    aud.getDataHora() != null ? aud.getDataHora().format(formatter) : "-",
                    aud.getTabela(),
                    aud.getOperacao(),
                    aud.getIdFuncionario() != null ? aud.getIdFuncionario() : "-",
                    aud.getDetalhes()
            });
        }
    }
}
