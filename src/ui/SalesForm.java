package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.toedter.calendar.JDateChooser;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.Chunk;
import database.DatabaseHelper;
import models.Inventory;
import dao.InventoryDAO;
import java.util.*;
import java.awt.*;
import java.io.*;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalesForm extends JFrame {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField txtScanIMEI;
    private JTable tableInvoices, tableItems;
    private DefaultTableModel invoiceTableModel, itemTableModel;
    private JTextField txtSearchInvoiceID, txtSearchSupplier;
    private JDateChooser dateFrom, dateTo;
    private JButton btnMarkAsPending, btnDeleteInvoice, btnRefresh, btnCreateOrder, btnAddItem, btnUpdateInvoice, btnDeleteItem, btnSearch, btnFilter, btnMarkPaid, btnExportPDF, btnExportExcel;
    private List<Inventory> currentOrderItems = new ArrayList<>();
    private String currentInvoiceID;
    private String selectedInvoiceStatus;
    private List<Inventory> originalOrderItems = new ArrayList<>();
    private boolean isCreatingNewOrder = false; // distinguish whether a new order is being created or not
    private Set<String> imeisRestoredToInventory = new HashSet<>();
    private JLabel lblInvoiceCount;
    
    
    public SalesForm() {
        setTitle("Sale Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        addEventListeners();
        pack();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top Panel (Control Buttons and Search)
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtScanIMEI = new JTextField(15);
        
        
        btnCreateOrder = new JButton("Create Order");
        btnAddItem = new JButton("Add Item");
        btnSearch = new JButton("Search by Invoice");
        btnFilter = new JButton("Filter");
        btnMarkPaid = new JButton("Mark as Paid");
        btnExportPDF = new JButton("Export PDF Receipt");
        btnExportExcel = new JButton("Export Invoice (Excel)");
        btnDeleteItem = new JButton("Delete Item");
        btnUpdateInvoice = new JButton("Update Invoice");
        btnRefresh = new JButton("Clear Filter");
        btnDeleteInvoice = new JButton("Delete Invoice");
        btnMarkAsPending = new JButton("Mark as Pending");

        txtSearchInvoiceID = new JTextField(10);
        txtSearchSupplier = new JTextField(10);
        dateFrom = new JDateChooser();
        dateTo = new JDateChooser();

        actionPanel.add(btnCreateOrder);
        actionPanel.add(new JLabel("Invoice ID:"));
        actionPanel.add(txtSearchInvoiceID);
        actionPanel.add(btnSearch);
        actionPanel.add(new JLabel("Scan IMEI:"));
        actionPanel.add(txtScanIMEI);
        actionPanel.add(btnAddItem);
        actionPanel.add(btnDeleteItem);

        filterPanel.add(new JLabel("Supplier Name:"));
        filterPanel.add(txtSearchSupplier);
        filterPanel.add(new JLabel("From:"));
        filterPanel.add(dateFrom);
        filterPanel.add(new JLabel("To:"));
        filterPanel.add(dateTo);
        filterPanel.add(btnFilter);
        filterPanel.add(btnRefresh);
        filterPanel.add(btnDeleteInvoice);
        
        topPanel.add(actionPanel);
        topPanel.add(filterPanel);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel (Tables)
        JPanel centerPanel = new JPanel(new GridLayout(2, 1));

//        invoiceTableModel = new DefaultTableModel(new String[]{"Invoice ID", "Sale Date", "Supplier Name", "Total Sale", "Status"}, 0);
        invoiceTableModel = new DefaultTableModel(new Object[]{"Select", "Invoice ID", "Sale Date", "Supplier Name", "Total Sale", "Status"}, 0) {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // Only allow check/uncheck
            }
        };
        tableInvoices = new JTable(invoiceTableModel);
        JScrollPane scrollInvoice = new JScrollPane(tableInvoices);
        lblInvoiceCount = new JLabel("Total invoices: 0");
        scrollInvoice.setPreferredSize(new Dimension(800, 150));

        itemTableModel = new DefaultTableModel(new String[]{"Import Date", "Product Name", "Details", "Capacity", "Color", "Carrier", "Serial IMEI", "Grade", "Battery Health", "Notes", "Sale Price"}, 0);
        tableItems = new JTable(itemTableModel);
        JScrollPane scrollItems = new JScrollPane(tableItems);

        centerPanel.add(scrollInvoice);
        centerPanel.add(scrollItems);
        centerPanel.add(lblInvoiceCount);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom Panel (PDF/Excel/Status)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnMarkAsPending);
        bottomPanel.add(btnMarkPaid);
        bottomPanel.add(btnExportPDF);
        bottomPanel.add(btnExportExcel);
        bottomPanel.add(btnUpdateInvoice);

        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void addEventListeners() {
    	btnCreateOrder.addActionListener(e -> {
    		isCreatingNewOrder = true; 
    		
    	    String invoiceID = generateInvoiceID(); // Random to make new invoice ID
    	    currentInvoiceID = invoiceID; // Save to add into SaleItem
    	    currentOrderItems.clear(); // Start new invoice
    	    itemTableModel.setRowCount(0); // Reset display table

    	    // Create dialog to input IMEI
    	    JDialog scanDialog = new JDialog(this, "Scan IMEI", true);
    	    scanDialog.setLayout(new BorderLayout());

    	    JPanel inputPanel = new JPanel(new FlowLayout());
    	    JTextField imeiField = new JTextField(15);
    	    JButton btnAdd = new JButton("Add");
    	    JButton btnFinish = new JButton("Done invoice");
    	    JLabel countLabel = new JLabel("Added: 0 products");
    	    countLabel.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));

    	    countLabel.setForeground(Color.BLUE);

    	    inputPanel.add(new JLabel("Enter IMEI:"));
    	    inputPanel.add(imeiField);
    	    inputPanel.add(btnAdd);
    	    inputPanel.add(btnFinish);
    	    scanDialog.add(inputPanel, BorderLayout.CENTER);
    	    scanDialog.add(countLabel, BorderLayout.SOUTH);

    	    btnAdd.addActionListener(ev -> {
    	        String imei = imeiField.getText().trim();
    	        if (imei.isEmpty()) return;

    	        List<Inventory> results = InventoryDAO.searchBySerialIMEI(imei);
    	        if (results != null && !results.isEmpty()) {
    	            Inventory product = results.get(0);
    	            
    	         // Check override IMEI before add
    	            boolean isDuplicate = currentOrderItems.stream()
    	                .anyMatch(item -> item.getSerialIMEI().equalsIgnoreCase(product.getSerialIMEI()));
    	            if (isDuplicate) {
    	                JOptionPane.showMessageDialog(scanDialog, "This product was added into the invoice!");
    	                imeiField.setText("");
    	                return;
    	            }
    	            
    	            currentOrderItems.add(product);

    	            itemTableModel.addRow(new Object[]{
    	            	product.getImportDate(),
    	                product.getProductName(),
    	                product.getDetails(),
    	                product.getCapacity(),
    	                product.getColor(),
    	                product.getCarrier(),
    	                product.getSerialIMEI(),
    	                product.getGrade(),
    	                product.getBatteryHealth(),
    	                product.getNotes(),
    	                product.getSalePrice()
    	            });
    	            
    	         // Show number of products added
    	            countLabel.setText("Added: " + currentOrderItems.size() + " products");

    	            imeiField.setText("");
    	        } else {
    	            JOptionPane.showMessageDialog(scanDialog, "Do not find the product with this IMEI!");
    	        }
    	    });

    	    btnFinish.addActionListener(ev -> {
    	        scanDialog.dispose(); // Close dialog
    	        completeOrder(); // Call create invoice function
    	    });

    	    scanDialog.pack();
    	    scanDialog.setLocationRelativeTo(this);
    	    scanDialog.setVisible(true);
    	});
    	
    	btnAddItem.addActionListener(e -> {
    	    String imei = txtScanIMEI.getText().trim();
    	    if (imei.isEmpty()) {
    	        JOptionPane.showMessageDialog(this, "Please input or scan IMEI.");
    	        return;
    	    }

    	    // Check override IMEI in the list was added
    	    for (Inventory inv : currentOrderItems) {
    	        if (inv.getSerialIMEI().equals(imei)) {
    	            JOptionPane.showMessageDialog(this, "This product have already been in this invoice.");
    	            return;
    	        }
    	    }

    	    Inventory found = fetchInventoryByIMEI(imei);
    	    if (found != null) {
    	        currentOrderItems.add(found);
    	        itemTableModel.addRow(new Object[]{
    	        		found.getImportDate(),
    	                found.getProductName(),
    	                found.getDetails(),
    	                found.getCapacity(),
    	                found.getColor(),
    	                found.getCarrier(),
    	                found.getSerialIMEI(),
    	                found.getGrade(),
    	                found.getBatteryHealth(),
    	                found.getNotes(),
    	                found.getSalePrice()
    	        });
    	        txtScanIMEI.setText("");
    	    } else {
    	        JOptionPane.showMessageDialog(this, "Do not find the product with IMEI: " + imei);
    	    }
    	});
    	
    	btnSearch.addActionListener(e -> {
            String inputID = txtSearchInvoiceID.getText().trim();
            if (inputID.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter the Invoice ID.");
                return;
            }
            
            invoiceTableModel.setRowCount(0); // clear old
            itemTableModel.setRowCount(0);
            currentOrderItems.clear();

            try (Connection conn = DatabaseHelper.getConnection()) {
                String sql = "SELECT * FROM SaleInvoice WHERE LOWER(invoiceID) = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, inputID.toLowerCase());
                    ResultSet rs = ps.executeQuery();


                    if (rs.next()) {
                        String invoiceID = rs.getString("invoiceID");
                        Date saleDate = rs.getDate("saleDate");
                        String supplierName = rs.getString("supplierName");
                        double total = rs.getDouble("totalSale");
                        selectedInvoiceStatus = rs.getString("status");
                        
                        invoiceTableModel.addRow(new Object[] {
                            false, invoiceID, saleDate.toString(), supplierName, total, selectedInvoiceStatus
                        });

                        currentInvoiceID = invoiceID; // save for action

                    } else {
                        JOptionPane.showMessageDialog(this, "No matching data found.");
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error when finding" + ex.getMessage());
            }
            imeisRestoredToInventory.clear();
        });

        tableInvoices.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = tableInvoices.getSelectedRow();
                if (selectedRow >= 0) {
                    String invoiceID = (String) invoiceTableModel.getValueAt(selectedRow, 1);
                    String status = (String) invoiceTableModel.getValueAt(selectedRow, 5);
                    currentInvoiceID = invoiceID;
                    selectedInvoiceStatus = status;

                    if (!isCreatingNewOrder) {
                        currentOrderItems.clear();
                        itemTableModel.setRowCount(0); // Only delete old value if do not create new invocie
                    }

                    loadSaleItems(invoiceID, status);
                }
            }
        });
        
        btnDeleteItem.addActionListener(e -> {
            if (!"PENDING".equalsIgnoreCase(selectedInvoiceStatus)) {
                JOptionPane.showMessageDialog(this, "Cannot delete because the invoice has been paid.");
                return;
            }

            int selectedRow = tableItems.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select the product you want to delete.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            String imei = (String) itemTableModel.getValueAt(selectedRow, 6); // Serial IMEI column

            // 1. Delete from SaleItem database
            try (Connection conn = DatabaseHelper.getConnection()) {
                conn.setAutoCommit(false);

                // Get product information to put back into Inventory
                Inventory removedItem = null;
                for (Inventory item : currentOrderItems) {
                    if (item.getSerialIMEI().equalsIgnoreCase(imei)) {
                        removedItem = item;
                        break;
                    }
                }

                if (removedItem == null) {
                    JOptionPane.showMessageDialog(this, "Product not found in memory.");
                    return;
                }

                // 2. Remove from SaleItem
                String deleteSQL = "DELETE FROM SaleItem WHERE invoiceID = ? AND serial_IMEI = ?";
                try (PreparedStatement psDelete = conn.prepareStatement(deleteSQL)) {
                    psDelete.setString(1, currentInvoiceID);
                    psDelete.setString(2, imei);
                    psDelete.executeUpdate();
                }

                // 3. Add back to Inventory
                String insertSQL = "INSERT INTO Inventory (importDate, productName, details, capacity, color, carrier, serial_IMEI, grade, batteryHealth, notes, salePrice) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement psInsert = conn.prepareStatement(insertSQL)) {
                	psInsert.setDate(1, removedItem.getImportDate());
                    psInsert.setString(2, removedItem.getProductName());
                    psInsert.setString(3, removedItem.getDetails());
                    psInsert.setString(4, removedItem.getCapacity());
                    psInsert.setString(5, removedItem.getColor());
                    psInsert.setString(6, removedItem.getCarrier());
                    psInsert.setString(7, removedItem.getSerialIMEI());
                    psInsert.setString(8, removedItem.getGrade());
                    psInsert.setInt(9, removedItem.getBatteryHealth());
                    psInsert.setString(10, removedItem.getNotes());
                    psInsert.setDouble(11, removedItem.getSalePrice());
                    psInsert.executeUpdate();
                }
                imeisRestoredToInventory.add(imei);
                conn.commit();

                currentOrderItems.remove(removedItem);
                itemTableModel.removeRow(selectedRow);
                JOptionPane.showMessageDialog(this, "Product removed and returned to inventory table.");

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error while deleting product: " + ex.getMessage());
            }
        });
        
        btnDeleteInvoice.addActionListener(e -> {
            int selectedRow = tableInvoices.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select an invoice to delete.");
                return;
            }

            String invoiceID = (String) invoiceTableModel.getValueAt(selectedRow, 1); // col 1 = invoiceID
            double totalSale = (double) invoiceTableModel.getValueAt(selectedRow, 4); // col 4 = totalSale
            String status = (String) invoiceTableModel.getValueAt(selectedRow, 5);    // col 5 = status

            if (!"PENDING".equalsIgnoreCase(status)) {
                JOptionPane.showMessageDialog(this, "Only invoices with Pending status can be deleted.");
                return;
            }

            if (totalSale > 0) {
                JOptionPane.showMessageDialog(this, "Cannot delete because order has products (TotalSale > 0).");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the invoice '" + invoiceID + "' ?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            try (Connection conn = DatabaseHelper.getConnection()) {
                String deleteSQL = "DELETE FROM SaleInvoice WHERE invoiceID = ?";
                try (PreparedStatement ps = conn.prepareStatement(deleteSQL)) {
                    ps.setString(1, invoiceID);
                    int affected = ps.executeUpdate();
                    if (affected > 0) {
                        JOptionPane.showMessageDialog(this, "The Invoice: " + invoiceID + " was successfully deleted");
                        invoiceTableModel.removeRow(selectedRow);
                        itemTableModel.setRowCount(0);
                        currentInvoiceID = null;
                        selectedInvoiceStatus = null;
                    } else {
                        JOptionPane.showMessageDialog(this, "Unable to delete invoice.");
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error when deleting invoice: " + ex.getMessage());
            }
        });
        
        
        btnUpdateInvoice.addActionListener(e -> {
            if (!"PENDING".equalsIgnoreCase(selectedInvoiceStatus)) {
                JOptionPane.showMessageDialog(this, "Only the invoices with status PENDING can be updated.");
                return;
            }

            try (Connection conn = DatabaseHelper.getConnection()) {
                conn.setAutoCommit(false);

                // 1. Find deleted products
                List<String> removedIMEIs = new ArrayList<>();
                for (Inventory original : originalOrderItems) {
                    boolean exists = currentOrderItems.stream().anyMatch(
                        item -> item.getSerialIMEI().equalsIgnoreCase(original.getSerialIMEI()));
                    if (!exists) removedIMEIs.add(original.getSerialIMEI());
                }

                // 2. Remove from SaleItem and return to Inventory
                for (String imei : removedIMEIs) {
                	if (imeisRestoredToInventory.contains(imei)) {
                		try (PreparedStatement psDel = conn.prepareStatement(
                                "DELETE FROM SaleItem WHERE invoiceID = ? AND serial_IMEI = ?")) {
                            psDel.setString(1, currentInvoiceID);
                            psDel.setString(2, imei);
                            psDel.executeUpdate();
                        }
                	}
                    
                }

                // 3. Find newly added products
                for (Inventory current : currentOrderItems) {
                    boolean isNew = originalOrderItems.stream().noneMatch(
                        ori -> ori.getSerialIMEI().equalsIgnoreCase(current.getSerialIMEI()));
                    if (isNew) {
                        // insert into SaleItem
                        try (PreparedStatement psIns = conn.prepareStatement(
                                "INSERT INTO SaleItem (invoiceID, importDate, productName, details, capacity, color, carrier, serial_IMEI, grade, batteryHealth, notes, salePrice) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                            psIns.setString(1, currentInvoiceID);
                            psIns.setDate(2, current.getImportDate());
                            psIns.setString(3, current.getProductName());
                            psIns.setString(4, current.getDetails());
                            psIns.setString(5, current.getCapacity());
                            psIns.setString(6, current.getColor());
                            psIns.setString(7, current.getCarrier());
                            psIns.setString(8, current.getSerialIMEI());
                            psIns.setString(9, current.getGrade());
                            psIns.setInt(10, current.getBatteryHealth());
                            psIns.setString(11, current.getNotes());
                            psIns.setDouble(12, current.getSalePrice());
                            psIns.executeUpdate();
                        }

                        // remove from inventory
                        try (PreparedStatement psDelInv = conn.prepareStatement(
                                "DELETE FROM Inventory WHERE serial_IMEI = ?")) {
                            psDelInv.setString(1, current.getSerialIMEI());
                            psDelInv.executeUpdate();
                        }
                    }
                }

                // 4. Update totalSale in SaleInvoice
                double newTotal = currentOrderItems.stream().mapToDouble(Inventory::getSalePrice).sum();
                try (PreparedStatement psUpdate = conn.prepareStatement(
                        "UPDATE SaleInvoice SET totalSale = ? WHERE invoiceID = ?")) {
                    psUpdate.setDouble(1, newTotal);
                    psUpdate.setString(2, currentInvoiceID);
                    psUpdate.executeUpdate();
                }

                conn.commit();

                JOptionPane.showMessageDialog(this, "Invoice updated successfully.");
                originalOrderItems = new ArrayList<>();
                for (Inventory item : currentOrderItems) {
                    originalOrderItems.add(new Inventory(item)); // new clone
                }
                imeisRestoredToInventory.clear(); // reset for next update

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error updating order: " + ex.getMessage());
            }
        });
        
        btnFilter.addActionListener(e -> {
            String supplierKeyword = txtSearchSupplier.getText().trim().toLowerCase();
            Date fromDate = dateFrom.getDate() != null ? new java.sql.Date(dateFrom.getDate().getTime()) : null;
            Date toDate = dateTo.getDate() != null ? new java.sql.Date(dateTo.getDate().getTime()) : null;

            invoiceTableModel.setRowCount(0);
            itemTableModel.setRowCount(0);
            currentOrderItems.clear();
            currentInvoiceID = null;
            selectedInvoiceStatus = null;

            StringBuilder query = new StringBuilder("SELECT * FROM SaleInvoice WHERE 1=1");
            List<Object> params = new ArrayList<>();

            if (!supplierKeyword.isEmpty()) {
                query.append(" AND LOWER(supplierName) LIKE ?");
                params.add("%" + supplierKeyword + "%");
            }
            if (fromDate != null) {
                query.append(" AND saleDate >= ?");
                params.add(fromDate);
            }
            if (toDate != null) {
                query.append(" AND saleDate <= ?");
                params.add(toDate);
            }

            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(query.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                ResultSet rs = ps.executeQuery();
                int count = 0;
                while (rs.next()) {
                    invoiceTableModel.addRow(new Object[]{
                        false,
                        rs.getString("invoiceID"),
                        rs.getDate("saleDate").toString(),
                        rs.getString("supplierName"),
                        rs.getDouble("totalSale"),
                        rs.getString("status")
                    });
                    count++;
                }
                lblInvoiceCount.setText("Total invoice: " + count);
                if (count == 0) {
                    JOptionPane.showMessageDialog(this, "No matching invoices found.");
                }
                
                if (count == 1) {
                    tableInvoices.setRowSelectionInterval(0, 0);
                    tableInvoices.dispatchEvent(new java.awt.event.MouseEvent(
                        tableInvoices, java.awt.event.MouseEvent.MOUSE_CLICKED,
                        System.currentTimeMillis(), 0, 0, 0, 1, false));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error while filtering data: " + ex.getMessage());
            }
        });
        
        btnMarkPaid.addActionListener(e -> {
            List<String> selectedInvoiceIDs = new ArrayList<>();
            for (int i = 0; i < invoiceTableModel.getRowCount(); i++) {
                Boolean selected = (Boolean) invoiceTableModel.getValueAt(i, 0);
                if (selected != null && selected) {
                    selectedInvoiceIDs.add((String) invoiceTableModel.getValueAt(i, 1));
                }
            }

            if (selectedInvoiceIDs.size() < 1) {
                JOptionPane.showMessageDialog(this, "Please select at least 1 invoices to mark as PAID.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to mark " + selectedInvoiceIDs.size() + " invoice is PAID?",
                    "Confirm", JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) return;

            try (Connection conn = DatabaseHelper.getConnection()) {
                conn.setAutoCommit(false);
                String sql = "UPDATE SaleInvoice SET status = 'PAID' WHERE invoiceID = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    for (String id : selectedInvoiceIDs) {
                        ps.setString(1, id);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();

                for (int i = 0; i < invoiceTableModel.getRowCount(); i++) {
                    Boolean selected = (Boolean) invoiceTableModel.getValueAt(i, 0);
                    if (selected != null && selected) {
                        invoiceTableModel.setValueAt("PAID", i, 5);
                        invoiceTableModel.setValueAt(false, i, 0); // reset checkbox
                    }
                }

                JOptionPane.showMessageDialog(this, "Updated PAID status for selected invoices.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Status update error: " + ex.getMessage());
            }
        });
        
        btnMarkAsPending.addActionListener(e -> {
            int selectedRow = tableInvoices.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an invoice for which status needs to be undone.");
                return;
            }

            String invoiceID = (String) tableInvoices.getValueAt(selectedRow, 1); // Col 1 is invoiceID
            String currentStatus = (String) tableInvoices.getValueAt(selectedRow, 5); // Col 5 is status

            if (!"PAID".equalsIgnoreCase(currentStatus)) {
                JOptionPane.showMessageDialog(this, "Can only change status from PAID to PENDING.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to change the status of invoice [" + invoiceID + "] to PENDING?",
                "Confirm undo",
                JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) return;

            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE SaleInvoice SET status = 'PENDING' WHERE invoiceID = ?")) {
                ps.setString(1, invoiceID);
                int affected = ps.executeUpdate();
                if (affected > 0) {
                    tableInvoices.setValueAt("PENDING", selectedRow, 5); // update table
                    selectedInvoiceStatus = "PENDING"; // Update global state variables if needed
                    JOptionPane.showMessageDialog(this, "Undo status successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Unable to update invoice status.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error while updating status: " + ex.getMessage());
            }
        });
        
        btnRefresh.addActionListener(e -> {
            txtSearchInvoiceID.setText("");
            txtSearchSupplier.setText("");
            dateFrom.setDate(null);
            dateTo.setDate(null);
            invoiceTableModel.setRowCount(0);
            itemTableModel.setRowCount(0);
            currentOrderItems.clear();
            currentInvoiceID = null;
            selectedInvoiceStatus = null;
            lblInvoiceCount.setText("Total invoices: 0");
        });
        
        btnExportPDF.addActionListener(e -> {
            int rowCount = invoiceTableModel.getRowCount();
            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this, "No data available for invoice.");
                return;
            }

            List<String> selectedInvoiceIDs = new ArrayList<>();
            double totalSum = 0.0;
            String supplierName = null;

            for (int i = 0; i < rowCount; i++) {
                Boolean isSelected = (Boolean) invoiceTableModel.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    String invoiceID = (String) invoiceTableModel.getValueAt(i, 1);
                    Double totalSale = (Double) invoiceTableModel.getValueAt(i, 4);
                    selectedInvoiceIDs.add(invoiceID);
                    totalSum += totalSale;

                    if (supplierName == null) {
                        supplierName = (String) invoiceTableModel.getValueAt(i, 3);
                    }
                }
            }

            if (selectedInvoiceIDs.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select at least 1 invoice to export.");
                return;
            }

            // Select where to save the file
            JFileChooser fileChooser = new JFileChooser();
            String defaultFileName = "receipt_" + String.join("-", selectedInvoiceIDs) + "_" + supplierName + ".pdf";
            fileChooser.setSelectedFile(new File(defaultFileName));
            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File fileToSave = fileChooser.getSelectedFile();

            try {
                Document document = new Document(PageSize.A4);
                PdfWriter.getInstance(document, new FileOutputStream(fileToSave));
                document.open();

                // Fonts
                Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
                Font regularFont = new Font(Font.FontFamily.HELVETICA, 11);
                Font italicFont = new Font(Font.FontFamily.HELVETICA, 11, Font.ITALIC);

                // Header
                Paragraph header = new Paragraph();
                header.setAlignment(Element.ALIGN_LEFT);
                header.add(new Chunk("Supplier: " + supplierName + "\n", headerFont));
                header.add(new Chunk("Company: My Tech Company\n", headerFont));
                header.add(new Chunk("Issued: " + new java.util.Date().toString() + "\n\n", headerFont));
                document.add(header);

                // Body
                for (String invoiceID : selectedInvoiceIDs) {
                    for (int i = 0; i < rowCount; i++) {
                        if (invoiceID.equals(invoiceTableModel.getValueAt(i, 1))) {
                            Double total = (Double) invoiceTableModel.getValueAt(i, 4);
                            Paragraph line = new Paragraph();
                            line.add(new Chunk(invoiceID, regularFont));
                            line.add(new Chunk(" .......................................................................... ", regularFont));
                            line.add(new Chunk(String.format("$%.2f", total), regularFont));
                            document.add(line);
                        }
                    }
                    document.add(new Paragraph("\n"));
                }

                // Footer
                Paragraph totalParagraph = new Paragraph("Total: $" + String.format("%.2f", totalSum), headerFont);
                totalParagraph.setAlignment(Element.ALIGN_RIGHT);
                document.add(totalParagraph);

                document.add(new Paragraph("\n"));
                Paragraph thankYou = new Paragraph("Thank You and Have A Nice Day!!!", italicFont);
                thankYou.setAlignment(Element.ALIGN_CENTER);
                document.add(thankYou);

                document.close();

                JOptionPane.showMessageDialog(this, "Invoice successfully issued!");

                // Open PDF file with default browser
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(fileToSave.toURI());
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error when exporting file: " + ex.getMessage());
            }
        });
        
        btnExportExcel.addActionListener(e -> {
            int rowCount = invoiceTableModel.getRowCount();
            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this, "No data to export to Excel.");
                return;
            }

            for (int i = 0; i < rowCount; i++) {
                Boolean selected = (Boolean) invoiceTableModel.getValueAt(i, 0);
                if (selected != null && selected) {
                    String invoiceID = (String) invoiceTableModel.getValueAt(i, 1);
                    String supplierName = (String) invoiceTableModel.getValueAt(i, 3);

                    // Select save location
                    JFileChooser fileChooser = new JFileChooser();
                    String suggestedName = invoiceID + "_" + supplierName + ".xlsx";
                    fileChooser.setSelectedFile(new File(suggestedName));
                    int userSelection = fileChooser.showSaveDialog(this);
                    if (userSelection != JFileChooser.APPROVE_OPTION) {
                        continue; // skip if user cancels
                    }

                    File fileToSave = fileChooser.getSelectedFile();

                    try (Workbook workbook = new XSSFWorkbook()) {
                        Sheet sheet = workbook.createSheet("Invoice Items");

                        // Bold Font
                        CellStyle boldStyle = workbook.createCellStyle();
                        org.apache.poi.ss.usermodel.Font boldFont = workbook.createFont();
                        boldFont.setBold(true);
                        boldStyle.setFont(boldFont);

                        // 1. Enter invoiceID and supplierName information
                        Row rowHeader1 = sheet.createRow(0);
                        Cell cellSupplier = rowHeader1.createCell(0);
                        cellSupplier.setCellValue("Supplier: " + supplierName);
                        cellSupplier.setCellStyle(boldStyle);

                        Cell cellInvoiceID = rowHeader1.createCell(6);
                        cellInvoiceID.setCellValue("Invoice ID: " + invoiceID);
                        cellInvoiceID.setCellStyle(boldStyle);

                        // 2. Header for product table
                        String[] headers = {"Import Date", "Product Name", "Details", "Capacity", "Color", "Carrier", "Serial IMEI", "Grade", "Battery Health", "Notes", "Sale Price"};
                        Row rowHeader2 = sheet.createRow(2);
                        for (int col = 0; col < headers.length; col++) {
                            Cell cell = rowHeader2.createCell(col);
                            cell.setCellValue(headers[col]);
                            cell.setCellStyle(boldStyle);
                        }

                        // 3. Write data from tableItems
                        int dataRowStart = 3;
                        for (int row = 0; row < tableItems.getRowCount(); row++) {
                            Row dataRow = sheet.createRow(dataRowStart++);
                            for (int col = 0; col < headers.length; col++) {
                                Object value = tableItems.getValueAt(row, col);
                                Cell cell = dataRow.createCell(col);
                                if (value instanceof Number) {
                                    cell.setCellValue(Double.parseDouble(value.toString()));
                                } else {
                                    cell.setCellValue(value != null ? value.toString() : "");
                                }
                            }
                        }

                        // Auto resize column
                        for (int col = 0; col < headers.length; col++) {
                            sheet.autoSizeColumn(col);
                        }

                        // Write to file
                        try (FileOutputStream fos = new FileOutputStream(fileToSave)) {
                            workbook.write(fos);
                        }

                        JOptionPane.showMessageDialog(this, "Exported Excel file: " + fileToSave.getName());

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(this, "Error when exporting Excel: " + ex.getMessage());
                    }
                }
            }
        });
        
    }
    
    private void completeOrder() {
        if (currentOrderItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no products in the order!");
            return;
        }

        String supplierName = JOptionPane.showInputDialog(this, "Enter the buyer name (Supplier):");
        if (supplierName == null || supplierName.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Buyer name cannot be left blank.");
            return;
        }
        Connection conn = null;
        try {
        	conn = DatabaseHelper.getConnection();
            conn.setAutoCommit(false); // Start Trading

            String invoiceID = currentInvoiceID;
            double total = currentOrderItems.stream().mapToDouble(Inventory::getSalePrice).sum();

            // 1. Insert into SaleInvoice table
            String insertInvoiceSQL = "INSERT INTO SaleInvoice (invoiceID, saleDate, supplierName, totalSale, status) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psInvoice = conn.prepareStatement(insertInvoiceSQL)) {
                psInvoice.setString(1, invoiceID);
                psInvoice.setDate(2, new java.sql.Date(System.currentTimeMillis()));
                psInvoice.setString(3, supplierName);
                psInvoice.setDouble(4, total);
                psInvoice.setString(5, "PENDING");
                psInvoice.executeUpdate();
            }

            // 2. Insert each product into the SaleItem table
            String insertItemSQL = "INSERT INTO SaleItem (invoiceID, importDate, productName, details, capacity, color, carrier, serial_IMEI, grade, batteryHealth, notes, salePrice) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psItem = conn.prepareStatement(insertItemSQL)) {
                for (Inventory item : currentOrderItems) {
                    psItem.setString(1, invoiceID);
                    psItem.setDate(2, item.getImportDate());
                    psItem.setString(3, item.getProductName());
                    psItem.setString(4, item.getDetails());
                    psItem.setString(5, item.getCapacity());
                    psItem.setString(6, item.getColor());
                    psItem.setString(7, item.getCarrier());
                    psItem.setString(8, item.getSerialIMEI());
                    psItem.setString(9, item.getGrade());
                    psItem.setInt(10, item.getBatteryHealth());
                    psItem.setString(11, item.getNotes());
                    psItem.setDouble(12, item.getSalePrice());
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            // 3. Delete product from Inventory table
            String deleteSQL = "DELETE FROM Inventory WHERE serial_IMEI = ?";
            try (PreparedStatement psDelete = conn.prepareStatement(deleteSQL)) {
                for (Inventory item : currentOrderItems) {
                    psDelete.setString(1, item.getSerialIMEI());
                    psDelete.addBatch();
                }
                psDelete.executeBatch();
            }

            conn.commit(); // Commit if everything is successful

            JOptionPane.showMessageDialog(this, "Create invoice successfully with ID number: " + invoiceID);
            currentOrderItems.clear();
            itemTableModel.setRowCount(0); // Clear product display board
            isCreatingNewOrder = false; // reset after completing the order

        } catch (Exception ex) {
        	try {
                if (conn != null) conn.rollback(); // rollback if error
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error creating order: " + ex.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // restore auto commit status
                    conn.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
    
    private void loadSaleItems(String invoiceID, String status) {
        itemTableModel.setRowCount(0);

        String itemSQL = "SELECT * FROM SaleItem WHERE invoiceID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement psItems = conn.prepareStatement(itemSQL)) {
            psItems.setString(1, invoiceID);
            ResultSet itemRS = psItems.executeQuery();

            while (itemRS.next()) {
                Inventory item = new Inventory();
                item.setImportDate(itemRS.getDate("importDate"));
                item.setProductName(itemRS.getString("productName"));
                item.setDetails(itemRS.getString("details"));
                item.setCapacity(itemRS.getString("capacity"));
                item.setColor(itemRS.getString("color"));
                item.setCarrier(itemRS.getString("carrier"));
                item.setSerialIMEI(itemRS.getString("serial_IMEI"));
                item.setGrade(itemRS.getString("grade"));
                item.setBatteryHealth(itemRS.getInt("batteryHealth"));
                item.setNotes(itemRS.getString("notes"));
                item.setSalePrice(itemRS.getDouble("salePrice"));

                currentOrderItems.add(item);
                itemTableModel.addRow(new Object[]{
                    item.getImportDate(), item.getProductName(), item.getDetails(), item.getCapacity(),
                    item.getColor(), item.getCarrier(), item.getSerialIMEI(), item.getGrade(),
                    item.getBatteryHealth(), item.getNotes(), item.getSalePrice()
                });
            }

            // Save the original
            originalOrderItems = new ArrayList<>();
            for (Inventory item : currentOrderItems) {
                originalOrderItems.add(new Inventory(item));
            }

            // Turn on/off buttons
            boolean editable = "PENDING".equalsIgnoreCase(status);
            txtScanIMEI.setEnabled(editable);
            btnAddItem.setEnabled(editable);
            btnDeleteItem.setEnabled(editable);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading product list: " + ex.getMessage());
        }
    }
    
    private Inventory fetchInventoryByIMEI(String imei) {
        Inventory inv = null;
        String sql = "SELECT * FROM Inventory WHERE serial_IMEI = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, imei);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                inv = new Inventory();
                inv.setImportDate(rs.getDate("importDate"));
                inv.setProductName(rs.getString("productName"));
                inv.setDetails(rs.getString("details"));
                inv.setCapacity(rs.getString("capacity"));
                inv.setColor(rs.getString("color"));
                inv.setCarrier(rs.getString("carrier"));
                inv.setSerialIMEI(rs.getString("serial_IMEI"));
                inv.setGrade(rs.getString("grade"));
                inv.setBatteryHealth(rs.getInt("batteryHealth"));
                inv.setNotes(rs.getString("notes"));
                inv.setSalePrice(rs.getDouble("salePrice"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return inv;
    }
    
    private String generateInvoiceID() {
        int random = (int)(Math.random() * 90000) + 10000; // random 6 digits
        return "INV" + (random * (Math.random() > 0.5 ? 7 : 8)); // 7 or 8 units apart
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SalesForm().setVisible(true));
    }
    
    
}
