package com.shlok.adminashirwadtradingco;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SharedPrefHelper {
    private static final String PREF_NAME = "OrdersPref";
    private static final String KEY_ORDERS = "orders";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public SharedPrefHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveOrders(List<Order> orders) {
        String json = gson.toJson(orders);
        sharedPreferences.edit().putString(KEY_ORDERS, json).apply();
    }

    public List<Order> getOrders() {
        String json = sharedPreferences.getString(KEY_ORDERS, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<Order>>() {}.getType();
        return gson.fromJson(json, type);
    }
}
