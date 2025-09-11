package com.shlok.adminashirwadtradingco;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SharedPrefHelper {
    private static final String PREFS_NAME = "OrderPrefs";
    private static final String KEY_ORDERS = "orders";
    private static final String PREF_MESSAGES = "messages";
    private static final String KEY_MESSAGES = "messages_list";

    private final SharedPreferences prefs;
    private final SharedPreferences messagesPrefs;
    private final Gson gson;

    public SharedPrefHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        messagesPrefs = context.getSharedPreferences(PREF_MESSAGES, Context.MODE_PRIVATE);
    }

    // Save list of orders
    public void saveOrders(List<Order> orders) {
        String json = gson.toJson(orders);
        prefs.edit().putString(KEY_ORDERS, json).apply();
    }

    // Get list of orders
    public List<Order> getOrders() {
        String json = prefs.getString(KEY_ORDERS, "[]");
        Type type = new TypeToken<List<Order>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void saveMessages(List<Message> messages) {
        Gson gson = new Gson();
        String json = gson.toJson(messages);
        messagesPrefs.edit().putString(KEY_MESSAGES, json).apply();
    }

    public List<Message> getMessages() {
        String json = messagesPrefs.getString(KEY_MESSAGES, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<Message>>(){}.getType();
        return new Gson().fromJson(json, type);
    }

    public boolean isUnread(String shop) {
        return messagesPrefs.getBoolean("unread_" + shop, true);
    }

    public void markAsRead(String shop) {
        messagesPrefs.edit().putBoolean("unread_" + shop, false).apply();
    }

    public void markAsUnread(String shop) {
        messagesPrefs.edit().putBoolean("unread_" + shop, true).apply();
    }


}
