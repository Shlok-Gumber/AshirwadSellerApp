package com.shlok.adminashirwadtradingco;

public class Message {
    private String text;
    private String time;
    private String shop;
    private String fcmToken;

    public Message(String text, String time, String shop, String fcmToken) {
        this.text = text;
        this.time = time;
        this.shop = shop;
        this.fcmToken = fcmToken;
    }

    public String getText() { return text; }
    public String getTime() { return time; }
    public String getShop() { return shop; }
    public String getFcmToken() { return fcmToken; }
}
