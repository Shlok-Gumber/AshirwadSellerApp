package com.shlok.adminashirwadtradingco;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.HashMap;
import java.util.Map;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "AdminAshirwadTradingCo";

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "onNewToken: " + token);
        saveTokenToFirestore(getApplicationContext(), token);
    }

    private void saveTokenToFirestore(Context context, String token) {
        String androidId = Settings.Secure.getString(
                context.getContentResolver(), Settings.Secure.ANDROID_ID);
        String docId = "seller-" + androidId;

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("updatedAt", System.currentTimeMillis());
        data.put("app", "seller");

        FirebaseFirestore.getInstance()
                .collection("fcmTokens")
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> Log.d(TAG, "Refreshed token saved"))
                .addOnFailureListener(e -> Log.w(TAG, "Failed to save refreshed token", e));
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        Log.d("FCM", "Message received: " + remoteMessage.getData());

        String title = "New Order";
        String message = "You have a new order";

        if (remoteMessage.getData().containsKey("type")) {
            String type = remoteMessage.getData().get("type");
            if ("order".equals(type)) {
                message = "Order details: " + remoteMessage.getData().get("order_details");
            }
        }

        showNotification(title, message);
    }

    private void showNotification(String title, String message) {
        String CHANNEL_ID = "order_channel";
        String CHANNEL_NAME = "Orders";

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for order notifications");
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(R.drawable.ic_notification)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        notificationManager.notify(1, builder.build());
    }

}
