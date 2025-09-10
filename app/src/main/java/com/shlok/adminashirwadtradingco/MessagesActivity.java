package com.shlok.adminashirwadtradingco;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MessagesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        LinearLayout container = findViewById(R.id.messagesContainer);

        SharedPrefHelper helper = new SharedPrefHelper(this);
        List<Message> messages = helper.getMessages();

        for (Message msg : messages) {
            TextView tv = new TextView(this);
            tv.setText(msg.getTime() + " - " + msg.getShop() + ": " + msg.getText());
            tv.setTextColor(getResources().getColor(android.R.color.white));
            tv.setPadding(8, 8, 8, 8);
            container.addView(tv);
        }
    }
}
