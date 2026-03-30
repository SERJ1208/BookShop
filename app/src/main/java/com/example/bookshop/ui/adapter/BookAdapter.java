package com.example.bookshop.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bookshop.data.BookEntity;
import com.example.bookshop.databinding.ItemBookBinding;
import com.example.bookshop.util.ResourceUtils;

import java.util.ArrayList;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {
    public interface BookClickListener {
        void onBookClick(BookEntity book);
    }

    private final BookClickListener listener;
    private final List<BookEntity> items = new ArrayList<>();

    public BookAdapter(BookClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<BookEntity> books) {
        items.clear();
        items.addAll(books);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BookViewHolder(ItemBookBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        BookEntity book = items.get(position);
        holder.binding.imageBook.setImageResource(ResourceUtils.resolveBookImage(holder.binding.getRoot().getContext(), book.imageName));
        holder.binding.tvTitle.setText(book.title);
        holder.binding.tvAuthor.setText(book.author);
        holder.binding.tvGenre.setText(book.genre);
        holder.binding.tvDescription.setText(book.shortDescription);
        holder.binding.tvPrice.setText(ResourceUtils.formatPrice(book.price));
        holder.binding.tvRating.setText("★ " + book.rating);
        holder.binding.getRoot().setOnClickListener(v -> listener.onBookClick(book));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        private final ItemBookBinding binding;

        public BookViewHolder(ItemBookBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
