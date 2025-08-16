package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import database.DatabaseHelper;
import models.Inventory;


public class InventoryDAO {
    private Connection conn;

    public InventoryDAO() throws SQLException {
        conn = DatabaseHelper.getConnection();
    }

    // 1. Add new products into the inventory
    public boolean addInventory(Inventory inv) {
        String sql = "INSERT INTO Inventory (importDate, productName, details, capacity, color, carrier, Serial_IMEI, Grade, BatteryHealth, Notes, salePrice, importPrice, supplierName) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, inv.getImportDate());
            ps.setString(2, inv.getProductName());
            ps.setString(3, inv.getDetails());
            ps.setString(4, inv.getCapacity());
            ps.setString(5, inv.getColor());
            ps.setString(6, inv.getCarrier());
            ps.setString(7, inv.getSerialIMEI());
            ps.setString(8, inv.getGrade());
            if (inv.getBatteryHealth() == 0) {
                ps.setNull(9, Types.INTEGER);
            } else {
                ps.setInt(9, inv.getBatteryHealth());
            }

            ps.setString(10, inv.getNotes());
            if (inv.getSalePrice() == 0.0) {
                ps.setNull(11, Types.DOUBLE);
            } else {
                ps.setDouble(11, inv.getSalePrice());
            }
            if (inv.getImportPrice() == 0.0) {
                ps.setNull(12, Types.DOUBLE);
            } else {
                ps.setDouble(12, inv.getImportPrice());
            }
            ps.setString(13, inv.getSupplierName());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Get all the products list
    public List<Inventory> getAllInventory() {
        List<Inventory> list = new ArrayList<>();
        String sql = "SELECT * FROM Inventory";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToInventory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 3. Update products in the inventory
    public boolean updateInventory(Inventory inv) {
        String sql = "UPDATE Inventory SET importDate=?, productName=?, details=?, capacity=?, color=?, carrier=?, Grade=?, BatteryHealth=?, Notes=?, salePrice=?, importPrice=?, supplierName=? WHERE Serial_IMEI=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, inv.getImportDate());
            ps.setString(2, inv.getProductName());
            ps.setString(3, inv.getDetails());
            ps.setString(4, inv.getCapacity());
            ps.setString(5, inv.getColor());
            ps.setString(6, inv.getCarrier());
            ps.setString(7, inv.getGrade());
            ps.setInt(8, inv.getBatteryHealth());
            ps.setString(9, inv.getNotes());
            ps.setDouble(10, inv.getSalePrice());
            ps.setDouble(11, inv.getImportPrice());
            ps.setString(12, inv.getSupplierName());
            ps.setString(13, inv.getSerialIMEI());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. Delete products in the inventory by Serial IMEI
    public boolean deleteInventoryByIMEI(String serialIMEI) {
        String sql = "DELETE FROM Inventory WHERE Serial_IMEI=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serialIMEI);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. Find the products by productName
    public List<Inventory> searchByProductName(String productName) {
        List<Inventory> list = new ArrayList<>();
        String sql = "SELECT * FROM Inventory WHERE productName LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + productName + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToInventory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public static List<Inventory> searchBySerialIMEI(String serialIMEI) {
        List<Inventory> result = new ArrayList<>();
        String query = "SELECT importDate, productName, details, capacity, color, carrier, " +
                       "Serial_IMEI, Grade, BatteryHealth, Notes, salePrice, importPrice, supplierName " +
                       "FROM Inventory WHERE Serial_IMEI LIKE ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, "%" + serialIMEI + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Inventory inv = new Inventory();
                inv.setImportDate(rs.getDate("importDate"));
                inv.setProductName(rs.getString("productName"));
                inv.setDetails(rs.getString("details"));
                inv.setCapacity(rs.getString("capacity"));
                inv.setColor(rs.getString("color"));
                inv.setCarrier(rs.getString("carrier"));
                inv.setSerialIMEI(rs.getString("Serial_IMEI"));
                inv.setGrade(rs.getString("Grade"));
                inv.setBatteryHealth(rs.getInt("BatteryHealth"));
                inv.setNotes(rs.getString("Notes"));
                inv.setSalePrice(rs.getDouble("salePrice"));
                inv.setImportPrice(rs.getDouble("importPrice"));
                inv.setSupplierName(rs.getString("supplierName"));
                result.add(inv);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    // 6. Filter products by importDate
    public List<Inventory> filterByImportDate(Date from, Date to) {
        List<Inventory> list = new ArrayList<>();
        String sql = "SELECT * FROM Inventory WHERE importDate BETWEEN ? AND ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToInventory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 7. Filter products by supplierName
    public List<Inventory> filterBySupplierName(String supplierName) {
        List<Inventory> list = new ArrayList<>();
        String sql = "SELECT * FROM Inventory WHERE supplierName LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + supplierName + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToInventory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 8. Check serial_IMEI does exist or not
    public boolean checkIfSerialExists(String serialIMEI) {
        String sql = "SELECT COUNT(*) FROM Inventory WHERE Serial_IMEI=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serialIMEI);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public Inventory findInventoryBySerial(String serialIMEI) {
        String query = "SELECT * FROM Inventory WHERE Serial_IMEI = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, serialIMEI);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Inventory inv = new Inventory();
                inv.setImportDate(rs.getDate("importDate"));
                inv.setProductName(rs.getString("productName"));
                inv.setDetails(rs.getString("details"));
                inv.setCapacity(rs.getString("capacity"));
                inv.setColor(rs.getString("color"));
                inv.setCarrier(rs.getString("carrier"));
                inv.setSerialIMEI(rs.getString("Serial_IMEI"));
                inv.setGrade(rs.getString("Grade"));
                inv.setBatteryHealth(rs.getInt("BatteryHealth"));
                inv.setNotes(rs.getString("Notes"));
                inv.setSalePrice(rs.getDouble("salePrice"));
                inv.setImportPrice(rs.getDouble("importPrice"));
                inv.setSupplierName(rs.getString("supplierName"));
                return inv;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Helper: Switch ResultSet to Inventory object
    private Inventory mapResultSetToInventory(ResultSet rs) throws SQLException {
        Inventory inv = new Inventory();
        inv.setInventoryID(rs.getInt("inventoryID"));
        inv.setImportDate(rs.getDate("importDate"));
        inv.setProductName(rs.getString("productName"));
        inv.setDetails(rs.getString("details"));
        inv.setCapacity(rs.getString("capacity"));
        inv.setColor(rs.getString("color"));
        inv.setCarrier(rs.getString("carrier"));
        inv.setSerialIMEI(rs.getString("Serial_IMEI"));
        inv.setGrade(rs.getString("Grade"));
        inv.setBatteryHealth(rs.getInt("BatteryHealth"));
        inv.setNotes(rs.getString("notes"));
        inv.setSalePrice(rs.getDouble("salePrice"));
        inv.setImportPrice(rs.getDouble("importPrice"));
        inv.setSupplierName(rs.getString("supplierName"));
        return inv;
    }
    
 // Calculate the total profit base on invoiceSale
    public double calculateProfit() {
        String sql = "SELECT SUM(S.unitPrice - I.importPrice) AS profit " +
                     "FROM Sales S " +
                     "JOIN Inventory I ON S.serial_IMEI = I.serial_IMEI";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble("profit");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
    
    public List<Inventory> filterInventory(String serialIMEI, Date fromDate, Date toDate) {
        List<Inventory> result = new ArrayList<>();
        String query = "SELECT * FROM Inventory WHERE 1=1";

        if (serialIMEI != null && !serialIMEI.isEmpty()) {
            query += " AND Serial_IMEI LIKE ?";
        }
        if (fromDate != null) {
            query += " AND importDate >= ?";
        }
        if (toDate != null) {
            query += " AND importDate <= ?";
        }

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            int index = 1;
            if (serialIMEI != null && !serialIMEI.isEmpty()) {
                stmt.setString(index++, "%" + serialIMEI + "%");
            }
            if (fromDate != null) {
                stmt.setDate(index++, fromDate);
            }
            if (toDate != null) {
                stmt.setDate(index++, toDate);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Inventory inv = new Inventory();
                inv.setProductName(rs.getString("productName"));
                inv.setSerialIMEI(rs.getString("Serial_IMEI"));
                inv.setColor(rs.getString("color"));
                inv.setCapacity(rs.getString("capacity"));
                inv.setCarrier(rs.getString("carrier"));
                inv.setSalePrice(rs.getDouble("unitPrice"));
                inv.setImportPrice(rs.getDouble("importPrice"));
                inv.setImportDate(rs.getDate("importDate"));
                result.add(inv);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }
}