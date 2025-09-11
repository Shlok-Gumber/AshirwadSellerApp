package com.shlok.adminashirwadtradingco;

import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class ChatActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        Log.d("ChatActivity", "onCreate called");

        LinearLayout container = findViewById(R.id.chatContainer);

        String shopName = getIntent().getStringExtra("shop_name");

        SharedPrefHelper helper = new SharedPrefHelper(this);
        List<Message> messages = helper.getMessages();

        for (Message msg : messages) {
            if (msg.getShop() != null && msg.getShop().equals(shopName)) {
                TextView tv = new TextView(this);
                tv.setText(msg.getTime() + " - " + msg.getText());
                tv.setTextColor(getResources().getColor(android.R.color.white));
                tv.setPadding(12, 12, 12, 12);
                container.addView(tv);
            }
        }
    }
}
