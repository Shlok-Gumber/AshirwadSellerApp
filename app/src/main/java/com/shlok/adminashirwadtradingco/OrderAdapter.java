package com.shlok.adminashirwadtradingco;

import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.Request;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;
    Context context;

    public OrderAdapter(List<Order> orderList, Context context) {
        this.orderList = orderList;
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
        holder.shopName.setText("Shop: " + order.getShopName());
        holder.ownerName.setText("Owner: " + order.getOwnerName());
        holder.contact.setText("Contact: " + order.getContact());
        holder.address.setText("Address: " + order.getAddress());
        holder.time.setText("Time: " + order.getFinalTime());

        String formattedOrder = "";
        try {
            JSONArray jsonArray = new JSONArray(order.getOrderDetails());
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String name = obj.optString("name");
                String qty = obj.optString("quantity");
                builder.append(name).append(" : ").append(qty).append("\n");
            }
            formattedOrder = builder.toString().trim();
        } catch (Exception e) {
            formattedOrder = order.getOrderDetails();
        }

        holder.orderDetails.setText("Order:\n" + formattedOrder);

        holder.btnTick.setOnClickListener(v -> {
            String buyerToken = order.getBuyerFcmToken().replace("\"", "");
            sendMessageToBuyer(buyerToken, "✅ Your order has been placed and will be delivered soon.");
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
                    sendMessageToBuyer(buyerToken, customMessage);
                } else {
                    Toast.makeText(context, "Message cannot be empty", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
            builder.show();
        });

        holder.btnDelete.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Delete Order")
                    .setMessage("Are you sure you want to delete this order?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        try {
                            // 1. Remove from SharedPreferences
                            android.content.SharedPreferences prefs = context.getSharedPreferences("OrderPrefs", Context.MODE_PRIVATE);
                            android.content.SharedPreferences.Editor editor = prefs.edit();

                            // Get current stored orders
                            String savedOrders = prefs.getString("orders", "[]");
                            JSONArray jsonArray = new JSONArray(savedOrders);

                            JSONArray updatedArray = new JSONArray();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject obj = jsonArray.getJSONObject(i);

                                if (!(obj.optString("shopName").equals(order.getShopName()) &&
                                        obj.optString("time").equals(order.getFinalTime()))) {
                                    updatedArray.put(obj);
                                }
                            }

                            // Save back updated orders
                            editor.putString("orders", updatedArray.toString());
                            editor.apply();

                            // 2. Remove from local list
                            orderList.remove(holder.getAdapterPosition());

                            // 3. Notify RecyclerView
                            notifyItemRemoved(holder.getAdapterPosition());
                            notifyItemRangeChanged(holder.getAdapterPosition(), orderList.size());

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
        TextView shopName, ownerName, contact, address, orderDetails, time, btnTick, btnMessage, btnDelete;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            shopName = itemView.findViewById(R.id.textShopName);
            ownerName = itemView.findViewById(R.id.textOwnerName);
            contact = itemView.findViewById(R.id.textContact);
            address = itemView.findViewById(R.id.textAddress);
            time = itemView.findViewById(R.id.textTime);
            orderDetails = itemView.findViewById(R.id.textOrderDetails);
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
