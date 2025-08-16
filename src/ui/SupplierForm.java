package ui;

import dao.SupplierDAO;
import models.Suppliers;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;

public class SupplierForm extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField txtName, txtAddress, txtPhone, txtEmail, txtSearch;
    private JComboBox<String> cbType, cbSearchBy;
    private JTable table;
    private DefaultTableModel tableModel;
    private SupplierDAO supplierDAO;

    public SupplierForm() throws SQLException {
        supplierDAO = new SupplierDAO();

        setTitle("Supplier Management");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

//         --------- NORTH: Form Input ---------
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(new TitledBorder("Supplier Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtName = new JTextField(15);
        txtAddress = new JTextField(15);
        txtPhone = new JTextField(15);
        txtEmail = new JTextField(15);
        cbType = new JComboBox<>(new String[]{"Inbound", "Outbound"});

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        inputPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(txtName, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 3;
        inputPanel.add(txtAddress, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        inputPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(txtPhone, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3;
        inputPanel.add(txtEmail, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        inputPanel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(cbType, gbc);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");

        inputPanel.add(btnAdd);
        inputPanel.add(btnUpdate);
        inputPanel.add(btnDelete);

        // --------- CENTER: Search Panel ---------
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(new TitledBorder("Search Supplier"));

        txtSearch = new JTextField(20);
        cbSearchBy = new JComboBox<>(new String[]{"Name", "Type"});
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(cbSearchBy);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        // --------- SOUTH: Table ---------
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Address", "Phone", "Email", "Type"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new TitledBorder("Supplier List"));

        // --------- ADD PANELS ---------
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // --------- Load data ---------
        loadSupplierData();

        // --------- Event listeners ---------
        btnAdd.addActionListener(e -> addSupplier());
        btnUpdate.addActionListener(e -> updateSupplier());
        btnDelete.addActionListener(e -> deleteSupplier());
        btnSearch.addActionListener(e -> searchSupplier());
        btnRefresh.addActionListener(e -> loadSupplierData());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtAddress.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    txtPhone.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    txtEmail.setText(tableModel.getValueAt(selectedRow, 4).toString());
                    cbType.setSelectedItem(tableModel.getValueAt(selectedRow, 5).toString());
                }
            }
        });
    }

    private void loadSupplierData() {
        try {
            tableModel.setRowCount(0);
            List<Suppliers> suppliers = supplierDAO.getAllSuppliers();
            for (Suppliers s : suppliers) {
                tableModel.addRow(new Object[]{
                        s.getSupplierID(),
                        s.getName(),
                        s.getAddress(),
                        s.getPhone(),
                        s.getEmail(),
                        s.getType()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading supplier list: " + e.getMessage());
        }
    }

    private void addSupplier() {
        try {
            Suppliers s = new Suppliers();
            s.setName(txtName.getText());
            s.setAddress(txtAddress.getText());
            s.setPhone(txtPhone.getText());
            s.setEmail(txtEmail.getText());
            s.setType(cbType.getSelectedItem().toString());

            supplierDAO.addSupplier(s);
            JOptionPane.showMessageDialog(this, "Adding successfully");
            loadSupplierData();
            txtName.setText("");
            txtAddress.setText("");
            txtPhone.setText("");
            txtEmail.setText("");
            cbType.setSelectedIndex(0);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding supplier: " + e.getMessage());
        }
    }

    private void updateSupplier() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select the line to update");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        try {
            Suppliers s = new Suppliers();
            s.setSupplierID(id);
            s.setName(txtName.getText());
            s.setAddress(txtAddress.getText());
            s.setPhone(txtPhone.getText());
            s.setEmail(txtEmail.getText());
            s.setType(cbType.getSelectedItem().toString());

            supplierDAO.updateSupplier(s);
            JOptionPane.showMessageDialog(this, "Update successful");
            loadSupplierData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error when updating supplier: " + e.getMessage());
        }
    }

    private void deleteSupplier() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select the row to delete");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        try {
            int confirm = JOptionPane.showConfirmDialog(this, "Confirm deletion of this supplier?");
            if (confirm == JOptionPane.YES_OPTION) {
                supplierDAO.deleteSupplier(id);
                JOptionPane.showMessageDialog(this, "Delete successful");
                loadSupplierData();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error when deleting supplier: " + e.getMessage());
        }
    }

    private void searchSupplier() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter search keyword");
            return;
        }

        try {
            tableModel.setRowCount(0);
            List<Suppliers> result;

            String selected = cbSearchBy.getSelectedItem().toString();
            if (selected.equals("Name")) {
                result = supplierDAO.searchSupplierByName(keyword);
            } else if (selected.equals("Type")) {
                result = supplierDAO.searchSupplierByType(keyword);
            } else {
                result = supplierDAO.searchSupplierByName(keyword);
            }

            for (Suppliers s : result) {
                tableModel.addRow(new Object[]{
                        s.getSupplierID(),
                        s.getName(),
                        s.getAddress(),
                        s.getPhone(),
                        s.getEmail(),
                        s.getType()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error while searching: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new SupplierForm().setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Form initialization error: " + e.getMessage());
            }
        });
    }
}