package models;

import java.util.Date;

public class SaleInvoice {
    private String invoiceID;
    private Date saleDate;
    private String supplierName;
    private double totalSale;
    private Status status;

    public enum Status {
        PENDING, PAID
    }

    public SaleInvoice() {}

    public SaleInvoice(String invoiceID, Date saleDate, String supplierName, double totalSale, Status status) {
        this.invoiceID = invoiceID;
        this.saleDate = saleDate;
        this.supplierName = supplierName;
        this.totalSale = totalSale;
        this.status = status;
    }

    // Getters and Setters
    public String getInvoiceID() {
        return invoiceID;
    }

    public void setInvoiceID(String invoiceID) {
        this.invoiceID = invoiceID;
    }

    public Date getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(Date saleDate) {
        this.saleDate = saleDate;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public double getTotalSale() {
        return totalSale;
    }

    public void setTotalSale(double totalSale) {
        this.totalSale = totalSale;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}