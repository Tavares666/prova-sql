package br.com.JAVA_TESTE2;

import com.exemplo.service.BibliotecaService;
import com.exemplo.ui.swing.BibliotecaFrame;
import com.exemplo.ui.swing.LoginDialog;

import javax.swing.*;

public class SwingMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ignored) {
            }

            BibliotecaService service = new BibliotecaService();
            LoginDialog dialog = new LoginDialog(null, service);
            dialog.setVisible(true);

            if (dialog.isAuthenticated()) {
                BibliotecaFrame frame = new BibliotecaFrame(service);
                frame.setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}




