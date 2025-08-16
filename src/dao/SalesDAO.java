package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import database.DatabaseHelper;
import models.SaleInvoice;
import models.SaleInvoice.Status;
import models.SaleItem;

public class SalesDAO {
    private Connection conn;

    public SalesDAO() throws SQLException {
    	conn = DatabaseHelper.getConnection();
    }

    
    // Create new invoice, add rollback if have error
    public boolean createSale(SaleInvoice invoice, List<SaleItem> items) {
        String insertInvoiceSQL = "INSERT INTO SaleInvoice (invoiceID, saleDate, supplierName, totalSale, status) VALUES (?, ?, ?, ?, ?)";
        String insertItemSQL = "INSERT INTO SaleItem (invoiceID, productName, details, capacity, color, carrier, serialIMEI, grade, batteryHealth, notes, salePrice) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            conn.setAutoCommit(false);

            // create new invoice
            try (PreparedStatement psInvoice = conn.prepareStatement(insertInvoiceSQL)) {
                psInvoice.setString(1, invoice.getInvoiceID());
                psInvoice.setDate(2, new java.sql.Date(invoice.getSaleDate().getTime()));
                psInvoice.setString(3, invoice.getSupplierName());
                psInvoice.setDouble(4, invoice.getTotalSale());
                psInvoice.setString(5, invoice.getStatus().name());
                psInvoice.executeUpdate();
            }

            // add each of items
            try (PreparedStatement psItem = conn.prepareStatement(insertItemSQL)) {
                for (SaleItem item : items) {
                    psItem.setString(1, item.getInvoiceID());
                    psItem.setString(2, item.getProductName());
                    psItem.setString(3, item.getDetails());
                    psItem.setString(4, item.getCapacity());
                    psItem.setString(5, item.getColor());
                    psItem.setString(6, item.getCarrier());
                    psItem.setString(7, item.getSerialIMEI());
                    psItem.setString(8, item.getGrade());
                    psItem.setInt(9, item.getBatteryHealth());
                    psItem.setString(10, item.getNotes());
                    psItem.setDouble(11, item.getSalePrice());
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            // If successful
            conn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    // Find invoiceID
    public SaleInvoice getInvoiceByID(String invoiceID) {
        String sql = "SELECT * FROM SaleInvoice WHERE invoiceID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, invoiceID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new SaleInvoice(
                    rs.getString("invoiceID"),
                    rs.getDate("saleDate"),
                    rs.getString("supplierName"),
                    rs.getDouble("totalSale"),
                    Status.valueOf(rs.getString("status"))
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    
    //Getting list of items by invoiceID
    public List<SaleItem> getItemsByInvoice(String invoiceID) {
        List<SaleItem> list = new ArrayList<>();
        String sql = "SELECT * FROM SaleItem WHERE invoiceID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, invoiceID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                SaleItem item = new SaleItem();
                item.setItemID(rs.getInt("itemID"));
                item.setInvoiceID(rs.getString("invoiceID"));
                item.setProductName(rs.getString("productName"));
                item.setDetails(rs.getString("details"));
                item.setCapacity(rs.getString("capacity"));
                item.setColor(rs.getString("color"));
                item.setCarrier(rs.getString("carrier"));
                item.setSerialIMEI(rs.getString("serialIMEI"));
                item.setGrade(rs.getString("grade"));
                item.setBatteryHealth(rs.getInt("batteryHealth"));
                item.setNotes(rs.getString("notes"));
                item.setSalePrice(rs.getDouble("salePrice"));
                list.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    //Update status of invoice and export PDF file
    public boolean markAsPaid(String invoiceID) {
        String sql = "UPDATE SaleInvoice SET status = 'PAID' WHERE invoiceID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, invoiceID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    
    // Filter invoice by supplierName or by Date
    public List<SaleInvoice> filterBySupplier(String supplierName) {
        List<SaleInvoice> list = new ArrayList<>();
        String sql = "SELECT * FROM SaleInvoice WHERE supplierName LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + supplierName + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new SaleInvoice(
                    rs.getString("invoiceID"),
                    rs.getDate("saleDate"),
                    rs.getString("supplierName"),
                    rs.getDouble("totalSale"),
                    Status.valueOf(rs.getString("status"))
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<SaleInvoice> filterByDateRange(Date from, Date to) {
        List<SaleInvoice> list = new ArrayList<>();
        String sql = "SELECT * FROM SaleInvoice WHERE saleDate BETWEEN ? AND ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new SaleInvoice(
                    rs.getString("invoiceID"),
                    rs.getDate("saleDate"),
                    rs.getString("supplierName"),
                    rs.getDouble("totalSale"),
                    Status.valueOf(rs.getString("status"))
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    
    //Calculate revenue
    public double calculateTotalRevenue(List<String> invoiceIDs) {
        if (invoiceIDs.isEmpty()) return 0.0;

        String placeholders = String.join(",", Collections.nCopies(invoiceIDs.size(), "?"));
        String sql = "SELECT SUM(totalSale) FROM SaleInvoice WHERE invoiceID IN (" + placeholders + ")";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < invoiceIDs.size(); i++) {
                ps.setString(i + 1, invoiceIDs.get(i));
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}