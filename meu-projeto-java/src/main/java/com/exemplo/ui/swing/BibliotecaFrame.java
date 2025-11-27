package com.exemplo.ui.swing;

import com.exemplo.model.Funcionario;
import com.exemplo.model.Usuario;
import com.exemplo.service.BibliotecaService;

import javax.swing.*;
import java.awt.*;

public class BibliotecaFrame extends JFrame {
    private final BibliotecaService service;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final LivrosPanel livrosPanel;
    private final EmprestimosPanel emprestimosPanel;
    private final UsuariosPanel usuariosPanel;
    private final FuncionariosPanel funcionariosPanel;
    private final ConsultasPanel consultasPanel;
    private final AuditoriaPanel auditoriaPanel;
    private final DashboardPanel dashboardPanel;

    public BibliotecaFrame(BibliotecaService service) {
        this.service = service;
        this.livrosPanel = new LivrosPanel(service);
        this.emprestimosPanel = new EmprestimosPanel(service);
        this.dashboardPanel = new DashboardPanel(service);
        this.usuariosPanel = new UsuariosPanel(service);
        this.funcionariosPanel = new FuncionariosPanel(service);
        this.consultasPanel = new ConsultasPanel(service);
        this.auditoriaPanel = new AuditoriaPanel(service);

        setTitle("Biblioteca - Painel do Funcionário");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);

        initLayout();
        showCard("dashboard");
    }

    private void initLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(livrosPanel, "livros");
        contentPanel.add(emprestimosPanel, "emprestimos");
        contentPanel.add(usuariosPanel, "usuarios");
        contentPanel.add(funcionariosPanel, "funcionarios");
        contentPanel.add(consultasPanel, "consultas");
        contentPanel.add(auditoriaPanel, "auditoria");
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setBackground(new Color(26, 35, 126));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));

        JLabel title = new JLabel("Biblioteca");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Informações do usuário logado (funcionário OU leitor)
        Funcionario funcionario = service.getFuncionarioLogado();
        Usuario cliente = service.getClienteLogado();

        String linha1;
        String linha2;
        if (funcionario != null) {
            linha1 = funcionario.getNome();
            linha2 = funcionario.getCargo();
        } else if (cliente != null) {
            linha1 = cliente.getNome();
            linha2 = "Usuário";
        } else {
            linha1 = "Não autenticado";
            linha2 = "";
        }

        JLabel subtitle = new JLabel("<html><b>" + linha1 + "</b><br/>" + linha2 + "</html>");
        subtitle.setForeground(new Color(197, 202, 233));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(8, 0, 24, 0));

        JButton dashboardButton = buildNavButton("Visão Geral", "dashboard");
        JButton livrosButton = buildNavButton("Livros Disponíveis", "livros");
        JButton emprestimosButton = buildNavButton("Empréstimos", "emprestimos");
        JButton usuariosButton = buildNavButton("Usuários", "usuarios");
        JButton funcionariosButton = buildNavButton("Funcionários", "funcionarios");
        JButton consultasButton = buildNavButton("Consultas", "consultas");
        JButton auditoriaButton = buildNavButton("Auditoria", "auditoria");

        // Se não for funcionário, desabilita seções administrativas
        boolean isFuncionarioLogado = service.getFuncionarioLogado() != null;
        if (!isFuncionarioLogado) {
            funcionariosButton.setEnabled(false);
            auditoriaButton.setEnabled(false);
        }

        sidebar.add(title);
        sidebar.add(subtitle);
        sidebar.add(dashboardButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(livrosButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(emprestimosButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(usuariosButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(funcionariosButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(consultasButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(auditoriaButton);
        sidebar.add(Box.createVerticalGlue());

        JButton sair = new JButton("Encerrar");
        sair.setAlignmentX(Component.CENTER_ALIGNMENT);
        sair.addActionListener(e -> {
            service.fazerLogout();
            dispose();
        });
        sidebar.add(sair);
        return sidebar;
    }

    private JButton buildNavButton(String text, String card) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        button.setBackground(new Color(48, 63, 159));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(e -> showCard(card));
        return button;
    }

    private void showCard(String card) {
        switch (card) {
            case "livros" -> livrosPanel.reload();
            case "emprestimos" -> emprestimosPanel.reload();
            case "usuarios" -> usuariosPanel.reload();
            case "funcionarios" -> funcionariosPanel.reload();
            case "auditoria" -> auditoriaPanel.reload();
            // consultas nao precisa de reload automatico
            default -> dashboardPanel.refresh();
        }
        cardLayout.show(contentPanel, card);
    }

    private static final class DashboardPanel extends JPanel {
        private final BibliotecaService service;
        private final JLabel livrosLabel = new JLabel("-");
        private final JLabel disponiveisLabel = new JLabel("-");
        private final JLabel usuariosLabel = new JLabel("-");
        private final JLabel pendentesLabel = new JLabel("-");
        private final JLabel vencidosLabel = new JLabel("-");

        private DashboardPanel(BibliotecaService service) {
            this.service = service;
            setLayout(new GridLayout(2, 3, 18, 18));
            setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
            setBackground(UIUtils.background());
            add(card("Livros cadastrados", livrosLabel, new Color(0x3949AB)));
            add(card("Livros disponíveis", disponiveisLabel, new Color(0x00897B)));
            add(card("Usuários ativos", usuariosLabel, new Color(0x6D4C41)));
            add(card("Empréstimos pendentes", pendentesLabel, new Color(0xFB8C00)));
            add(card("Empréstimos vencidos", vencidosLabel, new Color(0xC62828)));
        }

        private JPanel card(String title, JLabel valueLabel, Color color) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(color);
            panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setForeground(Color.WHITE.darker());
            titleLabel.setFont(titleLabel.getFont().deriveFont(Font.PLAIN, 13f));
            valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 32f));
            valueLabel.setForeground(Color.WHITE);

            panel.add(titleLabel, BorderLayout.NORTH);
            panel.add(valueLabel, BorderLayout.CENTER);
            return panel;
        }

        private void refresh() {
            livrosLabel.setText(String.valueOf(service.listarLivros().size()));
            disponiveisLabel.setText(String.valueOf(service.listarLivrosDisponiveis().size()));
            usuariosLabel.setText(String.valueOf(service.listarUsuarios().size()));
            pendentesLabel.setText(String.valueOf(service.listarEmprestimosPendentes().size()));
            vencidosLabel.setText(String.valueOf(service.listarEmprestimosVencidos().size()));
        }
    }
}
