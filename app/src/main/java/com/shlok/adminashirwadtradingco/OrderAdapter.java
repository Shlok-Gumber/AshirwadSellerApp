package com.shlok.adminashirwadtradingco;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.Request;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;
    Context context;

    public OrderAdapter(List<Order> orderList, Context context) {
        this.orderList = orderList;
        Collections.sort(this.orderList, (o1, o2) -> o2.getFinalTime().compareTo(o1.getFinalTime()));
        this.context = context;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.shopName.setText("Shop: " + order.getShopName().replace("\"", ""));
        holder.ownerName.setText("Owner: " + order.getOwnerName().replace("\"", ""));
        holder.contact.setText("Contact: " + order.getContact().replace("\"", ""));
        holder.address.setText("Address: " + order.getAddress().replace("\"", ""));
        holder.time.setText("Time: " + order.getFinalTime());

        // Make the whole item clickable to show order details
        holder.itemView.setOnClickListener(v -> {
            String formattedOrder = "";
            try {
                JSONArray jsonArray = new JSONArray(order.getOrderDetails());
                StringBuilder builder = new StringBuilder();
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    String name = obj.optString("name");
                    String qty = obj.optString("quantity");
                    String unit = obj.optString("unit");
                    builder.append(name).append(" - ").append(qty).append(" ").append(unit).append("\n");
                }
                formattedOrder = builder.toString().trim();
            } catch (Exception e) {
                formattedOrder = order.getOrderDetails();
            }

            CardView cardView = new CardView(context);
            cardView.setRadius(16f);
            cardView.setCardElevation(8f);
            cardView.setContentPadding(32, 32, 32, 32);

            TextView orderText = new TextView(context);
            orderText.setText(formattedOrder);
            orderText.setTextSize(16f);
            orderText.setTextColor(context.getResources().getColor(android.R.color.white));
            orderText.setPadding(16, 16, 16, 16);

            cardView.addView(orderText);

            AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(context);
            dialogBuilder.setTitle("Orders");
            dialogBuilder.setView(cardView);
            dialogBuilder.setPositiveButton("Close", null);
            dialogBuilder.show();
        });

        holder.btnTick.setOnClickListener(v -> {
            String buyerToken = order.getBuyerFcmToken().replace("\"", "");
            String shopName = order.getShopName().replace("\"", "");
            sendMessageToBuyer(buyerToken, "Your order has been placed and will be delivered soon.");

            SharedPrefHelper pref = new SharedPrefHelper(context);
            List<Message> messages = pref.getMessages();

            long timestamp = System.currentTimeMillis();
            SimpleDateFormat time = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
            String timeString = time.format(new Date(timestamp));

            Message newMessage = new Message("You: Your order has been placed and will be delivered soon.", timeString , shopName, buyerToken, "0");
            messages.add(newMessage);
            pref.saveMessages(messages);

        });

        holder.btnMessage.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Send Message to Buyer");

            final EditText input = new EditText(context);
            input.setHint("Enter your message here");
            builder.setView(input);

            builder.setPositiveButton("Send", (dialog, which) -> {
                String customMessage = input.getText().toString().trim();
                if (!customMessage.isEmpty()) {
                    String buyerToken = order.getBuyerFcmToken().replace("\"", "");
                    String shopName = order.getShopName().replace("\"", "");
                    sendMessageToBuyer(buyerToken, customMessage);

                    SharedPrefHelper pref = new SharedPrefHelper(context);
                    List<Message> messages = pref.getMessages();

                    long timestamp = System.currentTimeMillis();
                    SimpleDateFormat time = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
                    String timeString = time.format(new Date(timestamp));

                    Message newMessage = new Message("You: " + customMessage, timeString , shopName, buyerToken, "0");
                    messages.add(newMessage);
                    pref.saveMessages(messages);

                } else {
                    Toast.makeText(context, "Message cannot be empty", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
            builder.show();
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Order")
                    .setMessage("Are you sure you want to delete this order?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        try {
                            SharedPrefHelper helper = new SharedPrefHelper(context);
                            List<Order> orders = helper.getOrders();

                            for (int i = 0; i < orders.size(); i++) {
                                Order o = orders.get(i);
                                if (o.getShopName().equals(order.getShopName())
                                        && o.getFinalTime().equals(order.getFinalTime())) {
                                    orders.remove(i);
                                    break;
                                }
                            }
                            helper.saveOrders(orders);

                            int pos = holder.getAdapterPosition();
                            orderList.remove(pos);
                            notifyItemRemoved(pos);

                            Toast.makeText(context, "Order deleted", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(context, "Failed to delete order", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();
        });

    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView shopName, ownerName, contact, address, time, btnTick, btnMessage, btnDelete;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            shopName = itemView.findViewById(R.id.textShopName);
            ownerName = itemView.findViewById(R.id.textOwnerName);
            contact = itemView.findViewById(R.id.textContact);
            address = itemView.findViewById(R.id.textAddress);
            time = itemView.findViewById(R.id.textTime);
            btnTick = itemView.findViewById(R.id.btnTick);
            btnMessage = itemView.findViewById(R.id.btnMessage);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    private void sendMessageToBuyer(String buyerFcmToken, String message) {
        try {
            String url = "https://ashirwad-trading-co-api.onrender.com/send-message";

            JSONObject json = new JSONObject();
            json.put("buyer_fcm_token", buyerFcmToken);
            json.put("message_text", message);

            RequestQueue queue = Volley.newRequestQueue(context);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, json,
                    response -> Toast.makeText(context, "Message sent!", Toast.LENGTH_SHORT).show(),
                    error -> Toast.makeText(context, "Failed: " + error.getMessage(), Toast.LENGTH_SHORT).show());

            queue.add(request);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error sending message", Toast.LENGTH_SHORT).show();
        }
    }

}
