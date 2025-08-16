package models;

public class SaleItem {
    private int itemID; // optional auto-increment
    private String invoiceID;

    private String productName;
    private String details;
    private String capacity;
    private String color;
    private String carrier;
    private String serialIMEI;
    private String grade;
    private int batteryHealth;
    private String notes;
    private double salePrice;

    public SaleItem() {}

    public SaleItem(String invoiceID, String productName, String details, String capacity, String color,
                    String carrier, String serialIMEI, String grade, int batteryHealth, String notes, double salePrice) {
        this.invoiceID = invoiceID;
        this.productName = productName;
        this.details = details;
        this.capacity = capacity;
        this.color = color;
        this.carrier = carrier;
        this.serialIMEI = serialIMEI;
        this.grade = grade;
        this.batteryHealth = batteryHealth;
        this.notes = notes;
        this.salePrice = salePrice;
    }

    // Getters and Setters
    public int getItemID() {
        return itemID;
    }

    public void setItemID(int itemID) {
        this.itemID = itemID;
    }

    public String getInvoiceID() {
        return invoiceID;
    }

    public void setInvoiceID(String invoiceID) {
        this.invoiceID = invoiceID;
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
        return serialIMEI;
    }

    public void setSerialIMEI(String serialIMEI) {
        this.serialIMEI = serialIMEI;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public int getBatteryHealth() {
        return batteryHealth;
    }

    public void setBatteryHealth(int batteryHealth) {
        this.batteryHealth = batteryHealth;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public double getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(double salePrice) {
        this.salePrice = salePrice;
    }
}