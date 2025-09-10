package com.shlok.adminashirwadtradingco;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private static final String TAG = "AdminAshirwadTradingCo";
    private RecyclerView recyclerView;
    private OrderAdapter orderAdapter;
    private SharedPrefHelper sharedPrefHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        Button openMessages = findViewById(R.id.openMessagesButton);
        openMessages.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MessagesActivity.class);
            startActivity(intent);
        });


        recyclerView = findViewById(R.id.recyclerViewOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        sharedPrefHelper = new SharedPrefHelper(this);
        List<Order> orders = sharedPrefHelper.getOrders();

        orderAdapter = new OrderAdapter(orders, this);
        recyclerView.setAdapter(orderAdapter);

        // Ensure Firebase is initialized (usually auto, but safe to call)
        FirebaseApp.initializeApp(this);
        db = FirebaseFirestore.getInstance();

        // Get current FCM token and immediately save/update it
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                        return;
                    }
                    String token = task.getResult();
                    Log.d(TAG, "FCM Token: " + token);
                    saveTokenToFirestore(token);
                });

        String url = "https://ashirwad-trading-co-api.onrender.com/";
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest wakeupRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d(TAG, "Wake-up ping successful: " + response);
                },
                error -> {
                    Log.e(TAG, "Wake-up ping failed", error);
                }
        );

        wakeupRequest.setRetryPolicy(new DefaultRetryPolicy(
                60000, // 60 seconds timeout
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        queue.add(wakeupRequest);

    }

    private void saveTokenToFirestore(String token) {
        // Stable per device (changes on factory reset/profile), fine for your use-case
        String androidId = Settings.Secure.getString(
                getContentResolver(), Settings.Secure.ANDROID_ID);

        // Keep Seller docs identifiable; you can also prefix with "seller-"
        String docId = "seller-" + androidId;

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("updatedAt", System.currentTimeMillis());
        data.put("app", "AdminAshirwadTradingCo");

        db.collection("fcmTokens")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> Log.d(TAG, "Token saved/updated"))
                .addOnFailureListener(e -> Log.w(TAG, "Failed to save token", e));
    }
}
