package com.example.bookshop.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bookshop.R;
import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.data.OrderEntity;
import com.example.bookshop.data.OrderItemEntity;
import com.example.bookshop.data.UserEntity;
import com.example.bookshop.databinding.ItemAdminOrderBinding;
import com.example.bookshop.util.ResourceUtils;

import java.util.ArrayList;
import java.util.List;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.AdminOrderViewHolder> {
    public interface OrderActionListener {
        void onSaveStatus(OrderEntity order, String status);

        void onComplete(OrderEntity order);
    }

    private final BookShopDao dao;
    private final OrderActionListener listener;
    private final List<OrderEntity> items = new ArrayList<>();

    public AdminOrderAdapter(BookShopDao dao, OrderActionListener listener) {
        this.dao = dao;
        this.listener = listener;
    }

    public void submitList(List<OrderEntity> orders) {
        items.clear();
        items.addAll(orders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminOrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new AdminOrderViewHolder(ItemAdminOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull AdminOrderViewHolder holder, int position) {
        OrderEntity order = items.get(position);
        UserEntity user = dao.getUserById(order.userId);
        holder.binding.tvOrderHeader.setText("Заказ №" + order.id + " - " + (user == null ? "Пользователь" : user.name));
        holder.binding.tvOrderMeta.setText(
                "Статус: " + order.status +
                        "\nДата: " + order.createdAt +
                        "\nОплата: " + order.paymentMethod +
                        "\nДоставка: " + order.deliveryMethod +
                        "\nСумма: " + ResourceUtils.formatPrice(order.totalPrice)
        );
        holder.binding.tvOrderItems.setText(buildItemsText(dao.getOrderItems(order.id)));

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                holder.binding.getRoot().getContext(),
                R.array.order_statuses,
                android.R.layout.simple_spinner_item
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.binding.spinnerStatus.setAdapter(spinnerAdapter);
        holder.binding.spinnerStatus.setSelection(indexOfStatus(order.status));

        holder.binding.btnSaveStatus.setOnClickListener(v ->
                listener.onSaveStatus(order, holder.binding.spinnerStatus.getSelectedItem().toString())
        );
        holder.binding.btnCompleteOrder.setOnClickListener(v -> listener.onComplete(order));
    }

    private int indexOfStatus(String status) {
        if ("Оформлен".equals(status)) {
            return 1;
        }
        if ("Выполнен".equals(status)) {
            return 2;
        }
        return 0;
    }

    private String buildItemsText(List<OrderItemEntity> orderItems) {
        StringBuilder builder = new StringBuilder("Состав заказа:");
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

    static class AdminOrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminOrderBinding binding;

        public AdminOrderViewHolder(ItemAdminOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
