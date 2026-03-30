package com.example.bookshop.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bookshop.data.CartBookItem;
import com.example.bookshop.databinding.ItemCartBinding;
import com.example.bookshop.util.ResourceUtils;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    public interface CartActionListener {
        void onIncrease(CartBookItem item);

        void onDecrease(CartBookItem item);
    }

    private final CartActionListener listener;
    private final List<CartBookItem> items = new ArrayList<>();

    public CartAdapter(CartActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<CartBookItem> cartItems) {
        items.clear();
        items.addAll(cartItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CartViewHolder(ItemCartBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartBookItem item = items.get(position);
        holder.binding.imageBook.setImageResource(ResourceUtils.resolveBookImage(holder.binding.getRoot().getContext(), item.imageName));
        holder.binding.tvTitle.setText(item.title);
        holder.binding.tvAuthor.setText(item.author);
        holder.binding.tvPrice.setText(ResourceUtils.formatPrice(item.price));
        holder.binding.tvQuantity.setText(String.valueOf(item.quantity));
        holder.binding.btnPlus.setOnClickListener(v -> listener.onIncrease(item));
        holder.binding.btnMinus.setOnClickListener(v -> listener.onDecrease(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartBinding binding;

        public CartViewHolder(ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
