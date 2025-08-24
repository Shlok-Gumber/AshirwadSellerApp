package com.shlok.adminashirwadtradingco;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private static final String TAG = "AdminAshirwadTradingCo";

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
