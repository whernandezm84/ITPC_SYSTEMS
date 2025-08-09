package com.itpc.system.views;

import javax.swing.*;
import java.awt.*;

public class UserAdminView extends JPanel {
    public UserAdminView() {
        setLayout(new BorderLayout());

        JTable userTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(userTable);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(new JButton("Agregar"));
        buttonPanel.add(new JButton("Editar"));
        buttonPanel.add(new JButton("Eliminar"));

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}