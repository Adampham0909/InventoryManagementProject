package ui;

import dao.InventoryDAO;
import models.Inventory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.toedter.calendar.JDateChooser;

//import com.toedter.calendar.JDateChooser;

import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class InventoryForm extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField txtSearchSerial, txtProductName, txtDetails, txtCapacity, txtColor, txtCarrier, txtSerial, txtGrade, txtBattery, txtNotes, txtSalePrice, txtImportPrice, txtSupplier, txtSupplierName;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnReset, btnFilter, btnFind;
    private InventoryDAO inventoryDAO;
    private JDateChooser dateFrom, dateTo;

    public InventoryForm() {
        setTitle("Inventory Management");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        try {
            inventoryDAO = new InventoryDAO();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
            return;
        }

        initComponents();
        loadInventoryToTable();
        addEventListeners();
    }

    private void initComponents() {
    	// Add filter and search parts
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    	JLabel lblSearchSerial = new JLabel("Search:");
    	txtSearchSerial = new JTextField(10);	
    	JLabel lblSupplier = new JLabel("Supplier Name:");
        txtSupplierName = new JTextField(10);
    	JLabel lblFrom = new JLabel("From Date:");
    	dateFrom = new JDateChooser();
    	JLabel lblTo = new JLabel("To Date:");
    	dateTo = new JDateChooser();
    	btnFilter = new JButton("Filter");
    	btnFind = new JButton("Find");
    	

    	filterPanel.add(lblSearchSerial);
    	filterPanel.add(txtSearchSerial);
    	filterPanel.add(lblSupplier);
    	filterPanel.add(txtSupplierName);
    	filterPanel.add(lblFrom);
    	filterPanel.add(dateFrom);
    	filterPanel.add(lblTo);
    	filterPanel.add(dateTo);
    	filterPanel.add(btnFilter);
    	filterPanel.add(btnFind);

    	add(filterPanel, BorderLayout.LINE_START);
        
        JPanel formPanel = new JPanel(new GridLayout(7, 5, 10, 10));

        txtProductName = new JTextField();
        txtDetails = new JTextField();
        txtCapacity = new JTextField();
        txtColor = new JTextField();
        txtCarrier = new JTextField();
        txtSerial = new JTextField();
        txtGrade = new JTextField();
        txtBattery = new JTextField();
        txtNotes = new JTextField();
        txtSalePrice = new JTextField();
        txtImportPrice = new JTextField();
        txtSupplier = new JTextField();

        formPanel.setBorder(BorderFactory.createTitledBorder("Product Information"));

        formPanel.add(new JLabel("Product Name:"));
        formPanel.add(txtProductName);
        formPanel.add(new JLabel("Details:"));
        formPanel.add(txtDetails);
        formPanel.add(new JLabel("Capacity:"));
        formPanel.add(txtCapacity);
        formPanel.add(new JLabel("Color:"));
        formPanel.add(txtColor);
        formPanel.add(new JLabel("Carrier:"));
        formPanel.add(txtCarrier);
        formPanel.add(new JLabel("Serial/IMEI:"));
        formPanel.add(txtSerial);
        formPanel.add(new JLabel("Grade:"));
        formPanel.add(txtGrade);
        formPanel.add(new JLabel("Battery Health:"));
        formPanel.add(txtBattery);
        formPanel.add(new JLabel("Notes:"));
        formPanel.add(txtNotes);
        formPanel.add(new JLabel("Sale Price:"));
        formPanel.add(txtSalePrice);
        formPanel.add(new JLabel("Import Price:"));
        formPanel.add(txtImportPrice);
        formPanel.add(new JLabel("Supplier Name:"));
        formPanel.add(txtSupplier);
        
        inputPanel.add(filterPanel);
        inputPanel.add(Box.createVerticalStrut(10)); // distance between filter và form
        inputPanel.add(formPanel);

        // Buttons
        JPanel buttonPanel = new JPanel();
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnReset = new JButton("Reset");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnReset);
//        buttonPanel.add(btnFilter);
        // Table
        String[] columnNames = {"Import Date", "Product Name", "Details", "Capacity", "Color", "Carrier", "Serial_IMEI", "Grade", "Battery Health", "Notes", "Sale Price", "Import Price", "Supplier Name"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadInventoryToTable() {
        tableModel.setRowCount(0); // clear
        List<Inventory> list = inventoryDAO.getAllInventory();
        for (Inventory inv : list) {
            tableModel.addRow(new Object[]{
            		inv.getImportDate(),
                    inv.getProductName(),
                    inv.getDetails(),
                    inv.getCapacity(),
                    inv.getColor(),
                    inv.getCarrier(),
                    inv.getSerialIMEI(),
                    inv.getGrade(),                    inv.getBatteryHealth(),
                    inv.getNotes(),
                    inv.getSalePrice(),
                    inv.getImportPrice(),
                    inv.getSupplierName()                    
            });
        }
    }

    private void addEventListeners() {
        btnAdd.addActionListener(e -> addInventory());
        btnUpdate.addActionListener(e -> updateInventory());
        btnDelete.addActionListener(e -> deleteInventory());
        btnReset.addActionListener(e -> resetForm());
        btnFilter.addActionListener(e -> {
            try {
                String serialIMEI = txtSearchSerial.getText().trim();
                String supplierName = txtSupplierName.getText().trim();
                Date fromDate = null;
                Date toDate = null;

                // Get date if user choose
                if (dateFrom.getDate() != null && dateTo.getDate() != null) {
                    fromDate = new java.sql.Date(dateFrom.getDate().getTime()); // yyyy-MM-dd
                    toDate = new java.sql.Date(dateTo.getDate().getTime());
                }

                List<Inventory> filtered = new ArrayList<>();

                // Priority filter by serial first (if applicable)
                if (!serialIMEI.isEmpty()) {
                    filtered = InventoryDAO.searchBySerialIMEI(serialIMEI);

                // if do not have serial, but have supplierName
                } else if (!supplierName.isEmpty()) {
                    filtered = inventoryDAO.filterBySupplierName(supplierName);

                // if do not have serial & supplier, but have date
                } else if (fromDate != null && toDate != null) {
                    filtered = inventoryDAO.filterByImportDate(fromDate, toDate);

                } else {
                    JOptionPane.showMessageDialog(this, "Please choose at least one option for filtering");
                    return;
                }

                // Display result 
                tableModel.setRowCount(0);
                for (Inventory inv : filtered) {
                    tableModel.addRow(new Object[]{
                        inv.getImportDate(),
                        inv.getProductName(),
                        inv.getDetails(),
                        inv.getCapacity(),
                        inv.getColor(),
                        inv.getCarrier(),
                        inv.getSerialIMEI(),
                        inv.getGrade(),
                        inv.getBatteryHealth(),
                        inv.getNotes(),
                        inv.getSalePrice(),
                        inv.getImportPrice(),
                        inv.getSupplierName()
                    });
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Filtering error " + ex.getMessage());
            }
        });
        
        btnFind.addActionListener(e -> {
            try {
                String serialIMEI = txtSearchSerial.getText().trim();

                Inventory inv = inventoryDAO.findInventoryBySerial(serialIMEI);
                tableModel.setRowCount(0); // Clear table

                if (inv == null) {
                    JOptionPane.showMessageDialog(this, "Product maybe sold or not in stock");
                } else {
                    tableModel.addRow(new Object[]{
                        inv.getImportDate(),
                        inv.getProductName(),
                        inv.getDetails(),
                        inv.getCapacity(),
                        inv.getColor(),
                        inv.getCarrier(),
                        inv.getSerialIMEI(),
                        inv.getGrade(),
                        inv.getBatteryHealth(),
                        inv.getNotes(),
                        inv.getSalePrice(),
                        inv.getImportPrice(),
                        inv.getSupplierName()
                    });
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Finding error: " + ex.getMessage());
            }
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                	
                	// Check the value at each of box before call toString() to avoid NullPointerException
                    txtProductName.setText(handleNullValue(table.getValueAt(row, 1)));    // Product Name
                    txtDetails.setText(handleNullValue(table.getValueAt(row, 2)));       // Details
                    txtCapacity.setText(handleNullValue(table.getValueAt(row, 3)));      // Capacity
                    txtColor.setText(handleNullValue(table.getValueAt(row, 4)));         // Color
                    txtCarrier.setText(handleNullValue(table.getValueAt(row, 5)));       // Carrier
                    txtSerial.setText(handleNullValue(table.getValueAt(row, 6)));        // Serial_IMEI
                    txtGrade.setText(handleNullValue(table.getValueAt(row, 7)));         // Grade
                    txtBattery.setText(handleNullValue(table.getValueAt(row, 8)));       // BatteryHealth
                    txtNotes.setText(handleNullValue(table.getValueAt(row, 9)));         // Notes
                    txtSalePrice.setText(handleNullValue(table.getValueAt(row, 10)));    // Sale Price
                    txtImportPrice.setText(handleNullValue(table.getValueAt(row, 11)));  // Import Price
                    txtSupplier.setText(handleNullValue(table.getValueAt(row, 12)));     // Supplier
                }
            }
            	
            // Test function and replace the null value to default value
            private String handleNullValue(Object value) {
                if (value == null) {
                    return "";  // Or replace to "Does not have value yet" if you want to display an annoucement
                }
                return value.toString();
            }
        });
    }

    private void addInventory() {
        try {
            Inventory inv = getInventoryFromForm();
            if (inventoryDAO.checkIfSerialExists(inv.getSerialIMEI())) {
                JOptionPane.showMessageDialog(this, "Serial IMEI existed!");
                return;
            }
            if (inventoryDAO.addInventory(inv)) {
                JOptionPane.showMessageDialog(this, "Added!");
                loadInventoryToTable();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Adding failed.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateInventory() {
        try {
            Inventory inv = getInventoryFromForm();
            if (inventoryDAO.updateInventory(inv)) {
                JOptionPane.showMessageDialog(this, "Updating successfully!");
                loadInventoryToTable();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Updating failed.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteInventory() {
        String serial = txtSerial.getText();
        if (serial.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please choose the products to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you want to delete?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (inventoryDAO.deleteInventoryByIMEI(serial)) {
                JOptionPane.showMessageDialog(this, "Deleting succesfully.");
                loadInventoryToTable();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Deleting failed.");
            }
        }
    }

    private void resetForm() {
        txtProductName.setText("");
        txtDetails.setText("");
        txtCapacity.setText("");
        txtColor.setText("");
        txtCarrier.setText("");
        txtSerial.setText("");
        txtGrade.setText("");
        txtBattery.setText("");
        txtNotes.setText("");
        txtSalePrice.setText("");
        txtImportPrice.setText("");
        txtSupplier.setText("");
    }

    private Inventory getInventoryFromForm() throws Exception {
        Inventory inv = new Inventory();
        inv.setImportDate(new java.sql.Date(System.currentTimeMillis()));
        inv.setProductName(txtProductName.getText().trim());
        inv.setDetails(txtDetails.getText().trim());
        inv.setCapacity(txtCapacity.getText().trim());
        inv.setColor(txtColor.getText().trim());
        inv.setCarrier(txtCarrier.getText().trim());
        inv.setSerialIMEI(txtSerial.getText().trim());
        inv.setGrade(txtGrade.getText().trim());

        // Battery Health: if blank value = 0
        String batteryText = txtBattery.getText().trim();
        inv.setBatteryHealth(batteryText.isEmpty() ? 0 : Integer.parseInt(batteryText));

        inv.setNotes(txtNotes.getText().trim());

        // Sale Price
        String salePriceText = txtSalePrice.getText().trim();
        inv.setSalePrice(salePriceText.isEmpty() ? 0.0 : Double.parseDouble(salePriceText));

        // Import Price
        String importPriceText = txtImportPrice.getText().trim();
        inv.setImportPrice(importPriceText.isEmpty() ? 0.0 : Double.parseDouble(importPriceText));

        inv.setSupplierName(txtSupplier.getText().trim());
        return inv;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventoryForm().setVisible(true));
    }
}