package ui;

import com.toedter.calendar.JDateChooser;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;
import java.util.Date;

public class RevenueForm extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JDateChooser dateFrom, dateTo;
    private JButton btnFilter, btnExportExcel, btnRefresh;
    private JLabel lblTotalRevenue, lblTotalCost, lblProfit, lblPaidInvoices;

    public RevenueForm() {
        setTitle("Revenue & Profit Report");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Date pickers
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("From Date:"), gbc);
        dateFrom = new JDateChooser();
        gbc.gridx = 1;
        add(dateFrom, gbc);

        gbc.gridx = 2;
        add(new JLabel("To Date:"), gbc);
        dateTo = new JDateChooser();
        gbc.gridx = 3;
        add(dateTo, gbc);

        // Buttons
        gbc.gridx = 0; gbc.gridy = 1;
        btnFilter = new JButton("Filter");
        add(btnFilter, gbc);

        gbc.gridx = 1;
        btnRefresh = new JButton("Refresh");
        add(btnRefresh, gbc);

        gbc.gridx = 2;
        btnExportExcel = new JButton("Export Excel");
        add(btnExportExcel, gbc);

        // Labels
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        lblTotalRevenue = new JLabel("Total Revenue: $0.00");
        add(lblTotalRevenue, gbc);

        gbc.gridy = 3;
        lblTotalCost = new JLabel("Total Cost: $0.00");
        add(lblTotalCost, gbc);

        gbc.gridy = 4;
        lblProfit = new JLabel("Profit: $0.00");
        add(lblProfit, gbc);

        gbc.gridy = 5;
        lblPaidInvoices = new JLabel("Paid Invoices: 0");
        add(lblPaidInvoices, gbc);

        btnFilter.addActionListener(this::filterRevenue);
        btnRefresh.addActionListener(e -> resetFields());
        btnExportExcel.addActionListener(e -> exportToExcel());
    }

    private void filterRevenue(ActionEvent e) {
        Date from = dateFrom.getDate();
        Date to = dateTo.getDate();

        String query = "SELECT invoiceID, saleDate, supplierName, totalSale FROM SaleInvoice WHERE status = 'Paid'";
        if (from != null) query += " AND saleDate >= ?";
        if (to != null) query += " AND saleDate <= ?";

        double totalRevenue = 0, totalCost = 0;
        int invoiceCount = 0;

        try (Connection conn = database.DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            int i = 1;
            if (from != null) ps.setDate(i++, new java.sql.Date(from.getTime()));
            if (to != null) ps.setDate(i++, new java.sql.Date(to.getTime()));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String invoiceID = rs.getString("invoiceID");
                double totalSale = rs.getDouble("totalSale");
                totalRevenue += totalSale;
                invoiceCount++;

                // Calculate totalCost from SaleItem joined with Inventory
                try (PreparedStatement costStmt = conn.prepareStatement(
                        "SELECT SUM(importPrice) as totalCost FROM SaleItem si JOIN Inventory inv ON si.Serial_IMEI = inv.Serial_IMEI WHERE invoiceID = ?")) {
                    costStmt.setString(1, invoiceID);
                    ResultSet costRS = costStmt.executeQuery();
                    if (costRS.next()) totalCost += costRS.getDouble("totalCost");
                }
            }

            double profit = totalRevenue - totalCost;
            lblTotalRevenue.setText(String.format("Total Revenue: $%.2f", totalRevenue));
            lblTotalCost.setText(String.format("Total Cost: $%.2f", totalCost));
            lblProfit.setText(String.format("Profit: $%.2f", profit));
            lblPaidInvoices.setText("Paid Invoices: " + invoiceCount);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching data: " + ex.getMessage());
        }
    }

    private void resetFields() {
        dateFrom.setDate(null);
        dateTo.setDate(null);
        lblTotalRevenue.setText("Total Revenue: $0.00");
        lblTotalCost.setText("Total Cost: $0.00");
        lblProfit.setText("Profit: $0.00");
        lblPaidInvoices.setText("Paid Invoices: 0");
    }

    private void exportToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Revenue Report");
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection != JFileChooser.APPROVE_OPTION) return;

        File fileToSave = fileChooser.getSelectedFile();
        if (!fileToSave.getName().endsWith(".xlsx")) {
            fileToSave = new File(fileToSave.getAbsolutePath() + ".xlsx");
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Revenue Report");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Total Revenue");
            header.createCell(1).setCellValue("Total Cost");
            header.createCell(2).setCellValue("Profit");
            header.createCell(3).setCellValue("Paid Invoices");

            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue(lblTotalRevenue.getText().replace("Total Revenue: $", ""));
            row.createCell(1).setCellValue(lblTotalCost.getText().replace("Total Cost: $", ""));
            row.createCell(2).setCellValue(lblProfit.getText().replace("Profit: $", ""));
            row.createCell(3).setCellValue(lblPaidInvoices.getText().replace("Paid Invoices: ", ""));

            try (FileOutputStream fos = new FileOutputStream(fileToSave)) {
                workbook.write(fos);
            }

            JOptionPane.showMessageDialog(this, "Export successful to: " + fileToSave.getAbsolutePath());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
        }
    }
}