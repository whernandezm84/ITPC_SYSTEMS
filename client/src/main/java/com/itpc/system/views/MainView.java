package com.itpc.system.views;

import javax.swing.*;

public class MainView extends JFrame {
    public MainView() {
        setTitle("ITPC - Sistema Contable");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Aquí agregarías las pestañas principales
        // tabbedPane.addTab("Usuarios", new UserAdminView());
        // tabbedPane.addTab("Cartera", new WalletAccountsView());
        
        add(tabbedPane);
    }
}