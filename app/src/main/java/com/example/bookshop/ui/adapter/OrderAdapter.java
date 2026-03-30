package com.example.bookshop.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.data.OrderEntity;
import com.example.bookshop.data.OrderItemEntity;
import com.example.bookshop.databinding.ItemOrderBinding;
import com.example.bookshop.util.ResourceUtils;

import java.util.ArrayList;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private final BookShopDao dao;
    private final List<OrderEntity> items = new ArrayList<>();

    public OrderAdapter(BookShopDao dao) {
        this.dao = dao;
    }

    public void submitList(List<OrderEntity> orders) {
        items.clear();
        items.addAll(orders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OrderViewHolder(ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderEntity order = items.get(position);
        holder.binding.tvOrderTitle.setText("Заказ №" + order.id);
        holder.binding.tvOrderStatus.setText("Статус: " + order.status);
        holder.binding.tvOrderInfo.setText(
                "Дата: " + order.createdAt +
                        "\nОплата: " + order.paymentMethod +
                        "\nДоставка: " + order.deliveryMethod +
                        "\nСумма: " + ResourceUtils.formatPrice(order.totalPrice)
        );
        holder.binding.tvOrderItems.setText(buildItemsText(dao.getOrderItems(order.id)));
    }

    private String buildItemsText(List<OrderItemEntity> orderItems) {
        StringBuilder builder = new StringBuilder("Книги:");
        for (OrderItemEntity item : orderItems) {
            builder.append("\n• ")
                    .append(item.title)
                    .append(" x")
                    .append(item.quantity);
        }
        return builder.toString();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemOrderBinding binding;

        public OrderViewHolder(ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
