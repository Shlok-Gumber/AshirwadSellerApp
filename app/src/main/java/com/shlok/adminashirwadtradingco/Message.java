package com.shlok.adminashirwadtradingco;

public class Message {
    private String text;
    private String time;
    private String shop;

    public Message(String text, String time, String shop) {
        this.text = text;
        this.time = time;
        this.shop = shop;
    }

    public String getText() { return text; }
    public String getTime() { return time; }
    public String getShop() { return shop; }
}
