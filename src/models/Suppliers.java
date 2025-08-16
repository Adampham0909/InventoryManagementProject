package models;

public class Suppliers {
    private int supplierID;
    private String name;
    private String address;
    private String phone;
    private String email;
    private String type; // inbound or outbound

    // Default Constructor 
    public Suppliers() {
    }

    // Full Constructor
    public Suppliers(int supplierID, String name, String address, String phone, String email, String type) {
        this.supplierID = supplierID;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.type = type;
    }

    // Getters and Setters
    public int getSupplierID() {
        return supplierID;
    }

    public void setSupplierID(int supplierID) {
        this.supplierID = supplierID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    // Display suppliers infomation when using JComboBox, JTable, v.v.
    @Override
    public String toString() {
        return name;
    }
}