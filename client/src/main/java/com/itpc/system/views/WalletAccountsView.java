package com.itpc.system.views;

import com.itpc.system.controllers.WalletController;
import com.itpc.system.models.WalletAccount;
import com.itpc.system.utils.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class WalletAccountsView extends JFrame {
    private JTable resultsTable;
    private JButton queryButton, saveButton, clearButton, exportButton, uploadButton, addButton, removeButton;
    private JTextField brandField, binField, walletTypeField, creditTypeField, statusField;
    private JSpinner daysFromSpinner, daysToSpinner;
    private JTextField affectedWalletField, accountingAccountField;
    private JComboBox<String> recordStatusCombo;
    private WalletController walletController;

    public WalletAccountsView(WalletController walletController) {
        this.walletController = walletController;
        initUI();
    }

    private void initUI() {
        setTitle("ITPC - Cuentas de Cartera");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Panel principal con pestañas
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Pestaña de consulta/registro
        JPanel queryPanel = new JPanel(new BorderLayout());
        queryPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel de filtros
        JPanel filterPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204)),
            "Filtros",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(0, 51, 102))
        );

        filterPanel.add(createLabel("Marca:"));
        brandField = new JTextField();
        filterPanel.add(brandField);

        filterPanel.add(createLabel("BIN:"));
        binField = new JTextField();
        filterPanel.add(binField);

        filterPanel.add(createLabel("Tipo Cartera:"));
        walletTypeField = new JTextField();
        filterPanel.add(walletTypeField);

        filterPanel.add(createLabel("Tipo Crédito:"));
        creditTypeField = new JTextField();
        filterPanel.add(creditTypeField);

        filterPanel.add(createLabel("Estado Cartera:"));
        statusField = new JTextField();
        filterPanel.add(statusField);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        queryButton = createButton("Consultar", this::queryRecords);
        buttonPanel.add(queryButton);

        saveButton = createButton("Guardar", this::saveRecord);
        buttonPanel.add(saveButton);

        clearButton = createButton("Limpiar", this::clearFields);
        buttonPanel.add(clearButton);

        exportButton = createButton("Exportar", this::exportData);
        buttonPanel.add(exportButton);

        uploadButton = createButton("Subir desde TXT", this::uploadFromFile);
        buttonPanel.add(uploadButton);

        addButton = createButton("Agregar", this::addRecord);
        buttonPanel.add(addButton);

        removeButton = createButton("Quitar", this::removeRecord);
        buttonPanel.add(removeButton);

        // Panel de ingreso de datos
        JPanel inputPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204)),
            "Ingreso de Datos",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(0, 51, 102))
        );

        inputPanel.add(createLabel("Marca:"));
        JTextField inputBrand = new JTextField();
        inputPanel.add(inputBrand);

        inputPanel.add(createLabel("BIN:"));
        JTextField inputBin = new JTextField();
        inputPanel.add(inputBin);

        inputPanel.add(createLabel("Tipo Cartera:"));
        JTextField inputWalletType = new JTextField();
        inputPanel.add(inputWalletType);

        inputPanel.add(createLabel("Tipo Crédito:"));
        JTextField inputCreditType = new JTextField();
        inputPanel.add(inputCreditType);

        inputPanel.add(createLabel("Estado Cartera:"));
        JTextField inputStatus = new JTextField();
        inputPanel.add(inputStatus);

        inputPanel.add(createLabel("Días Desde:"));
        daysFromSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 365, 1));
        inputPanel.add(daysFromSpinner);

        inputPanel.add(createLabel("Días Hasta:"));
        daysToSpinner = new JSpinner(new SpinnerNumberModel(30, 0, 365, 1));
        inputPanel.add(daysToSpinner);

        inputPanel.add(createLabel("Cartera Afectada:"));
        affectedWalletField = new JTextField();
        inputPanel.add(affectedWalletField);

        inputPanel.add(createLabel("Cuenta Contable:"));
        accountingAccountField = new JTextField();
        inputPanel.add(accountingAccountField);

        inputPanel.add(createLabel("Estado Registro:"));
        recordStatusCombo = new JComboBox<>(new String[]{"ACTIVO", "INACTIVO", "PENDIENTE"});
        inputPanel.add(recordStatusCombo);

        // Panel de resultados
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204)),
            "Resultados",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(0, 51, 102))
        );

        String[] columnNames = {"Tipo Cartera", "Tipo Crédito", "Estado Cartera", "Dias Desde", "Dias Hasta", "Cartera Afectada"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultsTable = new JTable(model);
        resultsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        resultsTable.setRowHeight(25);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        resultPanel.add(scrollPane, BorderLayout.CENTER);

        // Organizar paneles
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(filterPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(resultPanel, BorderLayout.CENTER);

        queryPanel.add(topPanel, BorderLayout.NORTH);
        queryPanel.add(centerPanel, BorderLayout.CENTER);

        tabbedPane.addTab("Consulta/Registro", UIUtils.createScaledIcon("/images/search_icon.png", 20, 20), queryPanel);

        add(tabbedPane);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private JButton createButton(String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(new Color(0, 102, 204));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.addActionListener(listener);
        return button;
    }

    private void queryRecords(ActionEvent e) {
        try {
            List<WalletAccount> accounts = walletController.getFilteredWalletAccounts(
                brandField.getText(),
                binField.getText(),
                walletTypeField.getText(),
                creditTypeField.getText(),
                statusField.getText()
            );

            DefaultTableModel model = (DefaultTableModel) resultsTable.getModel();
            model.setRowCount(0);

            for (WalletAccount account : accounts) {
                model.addRow(new Object[]{
                    account.getWalletType(),
                    account.getCreditType(),
                    account.getWalletStatus(),
                    account.getDaysFrom(),
                    account.getDaysTo(),
                    account.getAffectedWallet()
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al consultar registros: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveRecord(ActionEvent e) {
        // Implementar lógica para guardar
    }

    private void clearFields(ActionEvent e) {
        brandField.setText("");
        binField.setText("");
        walletTypeField.setText("");
        creditTypeField.setText("");
        statusField.setText("");
        daysFromSpinner.setValue(0);
        daysToSpinner.setValue(30);
        affectedWalletField.setText("");
        accountingAccountField.setText("");
        recordStatusCombo.setSelectedIndex(0);
    }

    private void exportData(ActionEvent e) {
        // Implementar exportación
    }

    private void uploadFromFile(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar archivo TXT");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos de texto", "txt"));

        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            try {
                List<WalletAccount> importedAccounts = walletController.importFromFile(fileChooser.getSelectedFile());
                JOptionPane.showMessageDialog(this,
                    "Se importaron " + importedAccounts.size() + " registros correctamente",
                    "Importación exitosa", JOptionPane.INFORMATION_MESSAGE);

                // Actualizar tabla
                queryRecords(null);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Error al importar archivo: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addRecord(ActionEvent e) {
        // Implementar agregar registro
    }

    private void removeRecord(ActionEvent e) {
        // Implementar quitar registro
    }
}