package com.shlok.adminashirwadtradingco;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;

    public OrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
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
        holder.orderDetails.setText("Order: " + order.getOrderDetails());
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView shopName, ownerName, contact, address, orderDetails;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            shopName = itemView.findViewById(R.id.textShopName);
            ownerName = itemView.findViewById(R.id.textOwnerName);
            contact = itemView.findViewById(R.id.textContact);
            address = itemView.findViewById(R.id.textAddress);
            orderDetails = itemView.findViewById(R.id.textOrderDetails);
        }
    }
}
