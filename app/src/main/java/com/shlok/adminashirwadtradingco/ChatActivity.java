package com.shlok.adminashirwadtradingco;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {

    private LinearLayout container;
    private EditText messageEditText;
    private ImageButton sendMessageButton;
    private ScrollView scrollview;

    private String shopName;
    private String buyerFcmToken;
    private SharedPrefHelper helper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        Log.d("ChatActivity", "onCreate called");

        container = findViewById(R.id.messagesContainer);
        messageEditText = findViewById(R.id.messageEditText);
        sendMessageButton = findViewById(R.id.sendMessageButton);
        scrollview = findViewById(R.id.scrollView);

        shopName = getIntent().getStringExtra("shop_name");
        helper = new SharedPrefHelper(this);

        loadMessages();

        sendMessageButton.setOnClickListener(v -> {
            String msg = messageEditText.getText().toString().trim();
            if (!msg.isEmpty() && buyerFcmToken != null) {
                List <Message> messages = helper.getMessages();
                long timestamp = System.currentTimeMillis();
                SimpleDateFormat time = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
                String finalTime = time.format(new Date(timestamp));
                Message newMsg = new Message("You: " + msg, finalTime, shopName, buyerFcmToken);

                messages.add(newMsg);
                helper.saveMessages(messages);

                addMessageToUI(newMsg);

                sendMessageToBuyer(msg, buyerFcmToken);
                messageEditText.setText("");

                scrollview.post(() -> { scrollview.fullScroll(ScrollView.FOCUS_DOWN); });

            } else {
                Toast.makeText(this, "No buyer token found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadMessages() {
        container.removeAllViews();

        List<Message> messages = helper.getMessages();
        for (Message msg : messages) {
            if (msg.getShop() != null && msg.getShop().equals(shopName)) {
                if (msg.getFcmToken() != null) {
                    buyerFcmToken = msg.getFcmToken();
                }
                addMessageToUI(msg);
            }
        }

        scrollview.post(() -> { scrollview.fullScroll(ScrollView.FOCUS_DOWN); });
    }

    private void addMessageToUI(Message msg) {
        TextView tv = new TextView(this);
        tv.setMaxWidth(getResources().getDisplayMetrics().widthPixels / 2);
        tv.setTextColor(getResources().getColor(android.R.color.white));

        if (msg.getText().startsWith("You:")) {

            tv.setText(msg.getText() + "\n" + msg.getTime());
        } else {
            tv.setText(shopName + " - " + msg.getText() + "\n" + msg.getTime());
        }

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        params.setMargins(16, 8, 16, 8);

        if (msg.getText().startsWith("You:")) {
            params.gravity = android.view.Gravity.END;
            tv.setBackgroundResource(R.drawable.message_sent);
        } else {
            params.gravity = android.view.Gravity.START;
            tv.setBackgroundResource(R.drawable.message_received);
        }

        tv.setLayoutParams(params);
        container.addView(tv);
    }

    private void sendMessageToBuyer(String msgText, String buyerToken) {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {

                new Thread(() -> {
                    try {
                        URL url = new URL("https://ashirwad-trading-co-api.onrender.com/send-message");
                        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("POST");
                        conn.setRequestProperty("Content-Type", "application/json");
                        conn.setDoOutput(true);

                        JSONObject json = new JSONObject();
                        json.put("buyer_fcm_token", buyerToken);
                        json.put("message_text", msgText);

                        try (OutputStream os = conn.getOutputStream()) {
                            os.write(json.toString().getBytes());
                            os.flush();
                        }

                        int responseCode = conn.getResponseCode();
                        runOnUiThread(() -> {
                            if (responseCode == 200) {
                                Toast.makeText(this, "Message sent!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Failed to send", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

            } else {
                Toast.makeText(this, "Failed to get seller token", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
