package com.shlok.adminashirwadtradingco;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class MessagesActivity extends AppCompatActivity {

    private LinearLayout container;
    private SharedPrefHelper helper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        container = findViewById(R.id.messagesContainer);
        helper = new SharedPrefHelper(this);

        loadMessages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMessages();
    }

    private void loadMessages() {
        container.removeAllViews(); // clear old views

        List<Message> allMessages = helper.getMessages();

        Map<String, Message> latestMsgMap = new HashMap<>();
        for (Message msg : allMessages) {
            String shop = msg.getShop();
            if (shop != null) {
                if (!latestMsgMap.containsKey(shop) || msg.getTime().compareTo(latestMsgMap.get(shop).getTime()) > 0) {
                    latestMsgMap.put(shop, msg);
                }
            }
        }

        List<Message> sortedChats = new ArrayList<>(latestMsgMap.values());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Collections.sort(sortedChats, Comparator.comparing(Message::getTime).reversed());
        }

        for (Message msg : sortedChats) {
            String shop = msg.getShop();

            RelativeLayout chatRow = new RelativeLayout(this);
            chatRow.setPadding(32, 32, 32, 32);
            chatRow.setBackgroundColor(Color.BLACK);

            TextView shopText = new TextView(this);
            shopText.setText(shop);
            shopText.setTextSize(18f);
            shopText.setTextColor(Color.WHITE);
            shopText.setId(TextView.generateViewId());

            RelativeLayout.LayoutParams shopParams =
                    new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT,
                            RelativeLayout.LayoutParams.WRAP_CONTENT);
            shopParams.addRule(RelativeLayout.ALIGN_PARENT_START);
            chatRow.addView(shopText, shopParams);

            if (helper.isUnread(shop)) {
                TextView circle = new TextView(MessagesActivity.this);
                GradientDrawable shape = new GradientDrawable();
                shape.setShape(GradientDrawable.OVAL);
                shape.setColor(Color.GREEN);
                circle.setBackground(shape);

                RelativeLayout.LayoutParams circleParams =
                        new RelativeLayout.LayoutParams(30, 30);
                circleParams.addRule(RelativeLayout.ALIGN_PARENT_END);
                chatRow.addView(circle, circleParams);

                chatRow.setOnClickListener(v -> {
                    Intent intent = new Intent(MessagesActivity.this, ChatActivity.class);
                    intent.putExtra("shop_name", shop);

                    helper.markAsRead(shop);
                    chatRow.removeView(circle);

                    startActivity(intent);
                });
            } else {
                chatRow.setOnClickListener(v -> {
                    Intent intent = new Intent(MessagesActivity.this, ChatActivity.class);
                    intent.putExtra("shop_name", shop);
                    startActivity(intent);
                });
            }

            container.addView(chatRow);
        }
    }
}
