package com.shlok.adminashirwadtradingco;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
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

        String type = remoteMessage.getData().get("type");

        if ("order".equals(type)) {

            String shopName = remoteMessage.getData().get("shopName");
            String ownerName = remoteMessage.getData().get("ownerName");
            String contact = remoteMessage.getData().get("contactInfo");
            String address = remoteMessage.getData().get("shopAddress");
            String orderDetails = remoteMessage.getData().get("order_details");
            String buyerFcmToken = remoteMessage.getData().get("buyerFcmToken");

            long timestamp = System.currentTimeMillis();
            SimpleDateFormat time = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
            String finalTime = time.format(new Date(timestamp));

            Order newOrder = new Order(shopName, ownerName, contact, address, orderDetails, buyerFcmToken, finalTime);

            SharedPrefHelper helper = new SharedPrefHelper(getApplicationContext());
            List<Order> orders = helper.getOrders();
            orders.add(newOrder);
            helper.saveOrders(orders);

            showNotification("New Order", "From: " + shopName);

        } else if ("message".equals(type)) {
            String messageText = remoteMessage.getData().get("message_text");
            String shop = remoteMessage.getData().get("shop_name");
            String contact = remoteMessage.getData().get("contact_info");
            String fcmToken = remoteMessage.getData().get("buyer_fcm_token");
            long timestamp = System.currentTimeMillis();
            SimpleDateFormat time = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
            String finalTime = time.format(new Date(timestamp));

            Message newMessage = new Message(messageText, finalTime, shop, fcmToken, contact);

            SharedPrefHelper helper = new SharedPrefHelper(getApplicationContext());
            List<Message> messages = helper.getMessages();
            messages.add(newMessage);
            helper.saveMessages(messages);
            helper.markAsUnread(shop);

            showNotification("New Message", "From: " + shop);

            Log.d(TAG, "Message saved: " + messageText + " at " + finalTime);
        }
    }


    private void showNotification(String title, String message) {
        String CHANNEL_ID = "order_channel";
        String CHANNEL_NAME = "Orders";
        String MESSAGE_CHANNEL_ID = "message_channel";
        String MESSAGE_CHANNEL_NAME = "Messages";

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && title.equals("New Order")) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for order notifications");
            notificationManager.createNotificationChannel(channel);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && title.equals("New Message")) {
            NotificationChannel channel = new NotificationChannel(
                    MESSAGE_CHANNEL_ID,
                    MESSAGE_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for message notifications");
            notificationManager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent message_intent = new Intent(this, MessagesActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent message_pendingIntent = PendingIntent.getActivity(
                this,
                0,
                message_intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );


        if(title.equals("New Order")) {
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setSmallIcon(android.R.drawable.ic_dialog_email)
                    .setContentIntent(pendingIntent)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true);

            notificationManager.notify(1, builder.build());
        }

        else {
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, MESSAGE_CHANNEL_ID)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setSmallIcon(android.R.drawable.ic_dialog_email)
                    .setContentIntent(message_pendingIntent)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true);

            notificationManager.notify(1, builder.build());
        }

    }

}
