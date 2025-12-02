package com.alisha.pocketvault;

public class BillDataClass {

    private String billName;
    private double billAmount;
    private String billDate;
    private String imageURL;
    private String billDesc;
    private String key;

    public String getBillName() {
        return billName;
    }

    public void setBillName(String billName) {
        this.billName = billName;
    }

    public double getBillAmount() {
        return billAmount;
    }

    public void setBillAmount(double billAmount) {
        this.billAmount = billAmount;
    }

    public String getBillDate() {
        return billDate;
    }

    public void setBillDate(String billDate) {
        this.billDate = billDate;
    }

    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getBillDesc() {
        return billDesc;
    }

    public void setBillDesc(String billDesc) {
        this.billDesc = billDesc;
    }

    public BillDataClass(String billName, double billAmount, String billDate, String imageURL, String billDesc, String key) {
        this.billName = billName;
        this.billAmount = billAmount;
        this.billDate = billDate;
        this.imageURL = imageURL;
        this.billDesc = billDesc;
        this.key = key;
    }

    public BillDataClass() {

    }
}
