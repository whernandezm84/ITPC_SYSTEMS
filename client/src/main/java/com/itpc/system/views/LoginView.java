package com.itpc.system.views;

import com.itpc.system.controllers.AuthController;
import com.itpc.system.exceptions.AuthException;
import com.itpc.system.utils.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginView extends JFrame {
    private final AuthController authController;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton forgotPasswordButton;
    private JLabel statusLabel;

    public LoginView(AuthController authController) {
        this.authController = authController;
        initUI();
    }

    private void initUI() {
        setTitle("ITPC - Sistema Contable");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        UIUtils.centerWindow(this);

        // Panel principal con imagen de fondo
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(0, 102, 204);
                Color color2 = new Color(0, 153, 255);
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // Panel de login con efecto de vidrio
        JPanel loginPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2d.dispose();
            }
        };
        loginPanel.setOpaque(false);
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Logo ITPC
        ImageIcon logo = UIUtils.createScaledIcon("/images/itpc_logo.png", 250, 100);
        JLabel logoLabel = new JLabel(logo);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(logoLabel, gbc);

        // Título
        JLabel titleLabel = new JLabel("INICIO DE SESIÓN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 51, 102));
        gbc.gridy = 1;
        loginPanel.add(titleLabel, gbc);

        // Campos de formulario
        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel userLabel = new JLabel("Usuario:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginPanel.add(userLabel, gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        loginPanel.add(usernameField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel passLabel = new JLabel("Contraseña:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginPanel.add(passLabel, gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        loginPanel.add(passwordField, gbc);

        // Botón de login
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.CENTER;
        loginButton = new JButton("Iniciar Sesión");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(0, 102, 204));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        loginButton.addActionListener(this::performLogin);
        loginPanel.add(loginButton, gbc);

        // Enlace de recuperación
        gbc.gridy = 5;
        forgotPasswordButton = new JButton("¿Olvidó su contraseña?");
        forgotPasswordButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setBorderPainted(false);
        forgotPasswordButton.setForeground(new Color(0, 102, 204));
        forgotPasswordButton.addActionListener(this::recoverPassword);
        loginPanel.add(forgotPasswordButton, gbc);

        // Estado de conexión
        gbc.gridy = 6;
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        loginPanel.add(statusLabel, gbc);

        // Centrar el panel de login
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(loginPanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        // Verificar conexión al servidor al iniciar
        verifyServerConnection();
    }

    private void verifyServerConnection() {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return authController.checkServerConnection();
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        statusLabel.setText("Conectado al servidor");
                        statusLabel.setForeground(new Color(0, 150, 0));
                    }
                } catch (Exception e) {
                    statusLabel.setText("Error de conexión: " + e.getMessage());
                    statusLabel.setForeground(Color.RED);
                }
            }
        }.execute();
    }

    private void performLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Por favor ingrese usuario y contraseña",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        loginButton.setEnabled(false);
        statusLabel.setText("Autenticando...");
        statusLabel.setForeground(Color.BLUE);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                try {
                    return authController.login(username, password);
                } catch (AuthException ex) {
                    throw ex;
                } catch (Exception ex) {
                    throw new AuthException("Error de conexión con el servidor");
                }
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        dispose();
                        authController.showMainView();
                    }
                } catch (Exception ex) {
                    statusLabel.setText("Error: " + ex.getMessage());
                    statusLabel.setForeground(Color.RED);
                    JOptionPane.showMessageDialog(LoginView.this,
                        ex.getMessage(),
                        "Error de autenticación",
                        JOptionPane.ERROR_MESSAGE);
                } finally {
                    loginButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void recoverPassword(ActionEvent e) {
        String email = JOptionPane.showInputDialog(this,
            "<html>Ingrese su email registrado:<br><small>Se enviará un enlace para restablecer su contraseña</small></html>",
            "Recuperar contraseña", JOptionPane.QUESTION_MESSAGE);

        if (email != null && !email.isEmpty()) {
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    authController.recoverPassword(email);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get(); // Para capturar excepciones
                        JOptionPane.showMessageDialog(LoginView.this,
                            "<html>Se ha enviado un enlace de recuperación a su email.<br>" +
                            "Por favor revise su bandeja de entrada.</html>",
                            "Recuperación enviada",
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(LoginView.this,
                            "Error al solicitar recuperación: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }
}