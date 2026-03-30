package com.example.bookshop.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bookshop.databinding.ItemGenreBinding;

import java.util.ArrayList;
import java.util.List;

public class GenreAdapter extends RecyclerView.Adapter<GenreAdapter.GenreViewHolder> {
    public interface GenreClickListener {
        void onGenreClick(String genre);
    }

    private final GenreClickListener listener;
    private final List<String> items = new ArrayList<>();
    private String selectedGenre;

    public GenreAdapter(GenreClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<String> genres) {
        items.clear();
        items.addAll(genres);
        notifyDataSetChanged();
    }

    public void setSelectedGenre(String selectedGenre) {
        this.selectedGenre = selectedGenre;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GenreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new GenreViewHolder(ItemGenreBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull GenreViewHolder holder, int position) {
        String genre = items.get(position);
        holder.binding.tvGenre.setText(genre);
        holder.binding.tvGenre.setSelected(genre.equals(selectedGenre));
        holder.binding.tvGenre.setTextColor(holder.binding.getRoot().getContext().getColor(
                genre.equals(selectedGenre) ? com.example.bookshop.R.color.white : com.example.bookshop.R.color.text_primary
        ));
        holder.binding.getRoot().setOnClickListener(v -> listener.onGenreClick(genre));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class GenreViewHolder extends RecyclerView.ViewHolder {
        private final ItemGenreBinding binding;

        public GenreViewHolder(ItemGenreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
