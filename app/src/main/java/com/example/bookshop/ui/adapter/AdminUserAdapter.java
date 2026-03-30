package com.example.bookshop.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bookshop.data.UserEntity;
import com.example.bookshop.databinding.ItemAdminUserBinding;

import java.util.ArrayList;
import java.util.List;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.AdminUserViewHolder> {
    public interface UserActionListener {
        void onDelete(UserEntity user);
    }

    private final UserActionListener listener;
    private final List<UserEntity> items = new ArrayList<>();

    public AdminUserAdapter(UserActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<UserEntity> users) {
        items.clear();
        items.addAll(users);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminUserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new AdminUserViewHolder(ItemAdminUserBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull AdminUserViewHolder holder, int position) {
        UserEntity user = items.get(position);
        holder.binding.tvUserName.setText(user.name + (user.isAdmin ? " (админ)" : ""));
        holder.binding.tvUserInfo.setText("Почта: " + user.email + "\nТелефон: " + user.phone);
        holder.binding.btnDeleteUser.setEnabled(!user.isAdmin);
        holder.binding.btnDeleteUser.setOnClickListener(v -> listener.onDelete(user));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class AdminUserViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminUserBinding binding;

        public AdminUserViewHolder(ItemAdminUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
