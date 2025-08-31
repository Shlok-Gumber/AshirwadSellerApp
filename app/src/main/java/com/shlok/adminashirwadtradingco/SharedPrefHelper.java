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

    private final SharedPreferences prefs;
    private final Gson gson;

    public SharedPrefHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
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
}
