package dao;


import database.DatabaseHelper;
import models.Suppliers;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {
    private final Connection conn;

    public SupplierDAO() throws SQLException {
        conn = DatabaseHelper.getConnection();
    }

    // Add new a supplier
    public boolean addSupplier(Suppliers supplier) throws SQLException {
        String sql = "INSERT INTO Suppliers (name, address, phone, email, type) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, supplier.getName());
            stmt.setString(2, supplier.getAddress());
            stmt.setString(3, supplier.getPhone());
            stmt.setString(4, supplier.getEmail());
            stmt.setString(5, supplier.getType());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // get all suppliers' list
    public List<Suppliers> getAllSuppliers() throws SQLException {
        List<Suppliers> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM Suppliers";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Suppliers supplier = new Suppliers();
                supplier.setSupplierID(rs.getInt("supplierID"));
                supplier.setName(rs.getString("name"));
                supplier.setAddress(rs.getString("address"));
                supplier.setPhone(rs.getString("phone"));
                supplier.setEmail(rs.getString("email"));
                supplier.setType(rs.getString("type"));
                suppliers.add(supplier);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suppliers;
    }

    // update supplier's information
    public boolean updateSupplier(Suppliers supplier) throws SQLException {
        String sql = "UPDATE Suppliers SET name = ?, address = ?, phone = ?, email = ?, type = ? WHERE supplierID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, supplier.getName());
            stmt.setString(2, supplier.getAddress());
            stmt.setString(3, supplier.getPhone());
            stmt.setString(4, supplier.getEmail());
            stmt.setString(5, supplier.getType());
            stmt.setInt(6, supplier.getSupplierID());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // delete supplier by ID
    public boolean deleteSupplier(int supplierID) throws SQLException {
        String sql = "DELETE FROM Suppliers WHERE supplierID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, supplierID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Search supplier by name
    public List<Suppliers> searchSupplierByName(String name) throws SQLException {
        List<Suppliers> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM Suppliers WHERE name LIKE ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + name + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Suppliers supplier = new Suppliers();
                    supplier.setSupplierID(rs.getInt("supplierID"));
                    supplier.setName(rs.getString("name"));
                    supplier.setAddress(rs.getString("address"));
                    supplier.setPhone(rs.getString("phone"));
                    supplier.setEmail(rs.getString("email"));
                    supplier.setType(rs.getString("type"));
                    suppliers.add(supplier);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suppliers;
    }

    // Search supplier by type (inbound or outbound)
    public List<Suppliers> searchSupplierByType(String type) throws SQLException {
        List<Suppliers> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM Suppliers WHERE type = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, type);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Suppliers supplier = new Suppliers();
                    supplier.setSupplierID(rs.getInt("supplierID"));
                    supplier.setName(rs.getString("name"));
                    supplier.setAddress(rs.getString("address"));
                    supplier.setPhone(rs.getString("phone"));
                    supplier.setEmail(rs.getString("email"));
                    supplier.setType(rs.getString("type"));
                    suppliers.add(supplier);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suppliers;
    }
}