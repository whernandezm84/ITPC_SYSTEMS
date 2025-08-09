// ITPC_System/client/src/main/java/com/itpc/system/App.java
package com.itpc.system;

import com.itpc.system.controllers.AuthController;
import com.itpc.system.views.LoginView;
import javax.swing.*;

public class App {
    public static void main(String[] args) {
        try {
            // Establecer look and feel moderno
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Iniciar con la vista de login
            AuthController authController = new AuthController();
            LoginView loginView = new LoginView(authController);
            loginView.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Error al iniciar la aplicación: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}