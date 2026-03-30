package com.example.bookshop.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bookshop.data.BookEntity;
import com.example.bookshop.databinding.ItemFavoriteBinding;
import com.example.bookshop.util.ResourceUtils;

import java.util.ArrayList;
import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder> {
    public interface FavoriteActionListener {
        void onOpen(BookEntity book);

        void onAddToCart(BookEntity book);

        void onRemove(BookEntity book);
    }

    private final FavoriteActionListener listener;
    private final List<BookEntity> items = new ArrayList<>();

    public FavoriteAdapter(FavoriteActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<BookEntity> books) {
        items.clear();
        items.addAll(books);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FavoriteViewHolder(ItemFavoriteBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        BookEntity book = items.get(position);
        holder.binding.imageBook.setImageResource(ResourceUtils.resolveBookImage(holder.binding.getRoot().getContext(), book.imageName));
        holder.binding.tvTitle.setText(book.title);
        holder.binding.tvPrice.setText(ResourceUtils.formatPrice(book.price));
        holder.binding.getRoot().setOnClickListener(v -> listener.onOpen(book));
        holder.binding.btnFavoriteToCart.setOnClickListener(v -> listener.onAddToCart(book));
        holder.binding.btnRemoveFavorite.setOnClickListener(v -> listener.onRemove(book));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class FavoriteViewHolder extends RecyclerView.ViewHolder {
        private final ItemFavoriteBinding binding;

        public FavoriteViewHolder(ItemFavoriteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
