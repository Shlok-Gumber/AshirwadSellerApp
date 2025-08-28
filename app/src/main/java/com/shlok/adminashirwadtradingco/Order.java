package com.shlok.adminashirwadtradingco;

public class Order {
    private String shopName;
    private String ownerName;
    private String contact;
    private String address;
    private String orderDetails;


    public Order(String shopName, String ownerName, String contact, String address, String orderDetails) {
        this.shopName = shopName;
        this.ownerName = ownerName;
        this.contact = contact;
        this.address = address;
        this.orderDetails = orderDetails;
    }

    public String getShopName() { return shopName; }
    public String getOwnerName() { return ownerName; }
    public String getContact() { return contact; }
    public String getAddress() { return address; }
    public String getOrderDetails() { return orderDetails; }
}
