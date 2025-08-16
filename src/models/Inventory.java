package models;

import java.sql.Date;

public class Inventory {
    private int inventoryID;
    private Date importDate;
    private String productName;
    private String details;
    private String capacity;
    private String color;
    private String carrier;
    private String Serial_IMEI; // unique
    private String Grade;
    private int BatteryHealth;
    private String Notes;
    private double salePrice;
    private double importPrice;
    private String supplierName;

    // Default Constructor
    public Inventory() {
    }
    
    
    public Inventory(Inventory other) {
        this.importDate = other.getImportDate();
        this.productName = other.getProductName();
        this.details = other.getDetails();
        this.capacity = other.getCapacity();
        this.color = other.getColor();
        this.carrier = other.getCarrier();
        this.Serial_IMEI = other.getSerialIMEI();
        this.Grade = other.getGrade();
        this.BatteryHealth = other.getBatteryHealth();
        this.Notes = other.getNotes();
        this.salePrice = other.getSalePrice();
    }

    // Full Constructor
    public Inventory(int inventoryID, Date importDate, String productName, String details, String capacity,
                     String color, String carrier, String Serial_IMEI, String Grade, int BatteryHealth,
                     String Notes, double salePrice, double importPrice, String supplierName) {
        this.inventoryID = inventoryID;
        this.importDate = importDate;
        this.productName = productName;
        this.details = details;
        this.capacity = capacity;
        this.color = color;
        this.carrier = carrier;
        this.Serial_IMEI = Serial_IMEI;
        this.Grade = Grade;
        this.BatteryHealth = BatteryHealth;
        this.Notes = Notes;
        this.salePrice = salePrice;
        this.importPrice = importPrice;
        this.supplierName = supplierName;
    }

    // Getters và Setters
    public int getInventoryID() {
        return inventoryID;
    }

    public void setInventoryID(int inventoryID) {
        this.inventoryID = inventoryID;
    }

    public Date getImportDate() {
        return importDate;
    }

    public void setImportDate(Date importDate) {
        this.importDate = importDate;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getCapacity() {
        return capacity;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getCarrier() {
        return carrier;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public String getSerialIMEI() {
        return Serial_IMEI;
    }

    public void setSerialIMEI(String Serial_IMEI) {
        this.Serial_IMEI = Serial_IMEI;
    }

    public String getGrade() {
        return Grade;
    }

    public void setGrade(String Grade) {
        this.Grade = Grade;
    }

    public int getBatteryHealth() {
        return BatteryHealth;
    }

    public void setBatteryHealth(int BatteryHealth) {
        this.BatteryHealth = BatteryHealth;
    }

    public String getNotes() {
        return Notes;
    }

    public void setNotes(String Notes) {
        this.Notes = Notes;
    }

    public double getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(double salePrice) {
        this.salePrice = salePrice;
    }
    
    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }
    
    public double getImportPrice() {
        return importPrice;
    }

    public void setImportPrice(double importPrice) {
        this.importPrice = importPrice;
    }
     
    // Display all basic information when needed (if user use JComboBox or log)
    @Override
    public String toString() {
        return productName + " - " + Serial_IMEI;
    }
}