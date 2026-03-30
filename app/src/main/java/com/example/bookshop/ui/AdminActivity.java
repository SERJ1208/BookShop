package com.example.bookshop.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bookshop.R;
import com.example.bookshop.data.AppDatabase;
import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.data.OrderEntity;
import com.example.bookshop.data.UserEntity;
import com.example.bookshop.databinding.ActivityAdminBinding;
import com.example.bookshop.ui.adapter.AdminOrderAdapter;
import com.example.bookshop.ui.adapter.AdminUserAdapter;
import com.example.bookshop.util.SessionManager;

public class AdminActivity extends AppCompatActivity {
    private ActivityAdminBinding binding;
    private BookShopDao dao;
    private SessionManager sessionManager;
    private AdminUserAdapter userAdapter;
    private AdminOrderAdapter orderAdapter;
    private boolean showingUsers = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dao = AppDatabase.getInstance(this).bookShopDao();
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn() || !sessionManager.isAdmin()) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        binding.recyclerAdmin.setLayoutManager(new LinearLayoutManager(this));

        userAdapter = new AdminUserAdapter(user -> {
            if (user.isAdmin) {
                Toast.makeText(this, "Аккаунт администратора удалить нельзя", Toast.LENGTH_SHORT).show();
                return;
            }
            confirmDeleteUser(user);
        });

        orderAdapter = new AdminOrderAdapter(dao, new AdminOrderAdapter.OrderActionListener() {
            @Override
            public void onSaveStatus(OrderEntity order, String status) {
                dao.updateOrderStatus(order.id, status);
                loadCurrentSection();
                Toast.makeText(AdminActivity.this, "Статус заказа обновлен", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onComplete(OrderEntity order) {
                dao.updateOrderStatus(order.id, "Выполнен");
                loadCurrentSection();
                Toast.makeText(AdminActivity.this, "Заказ завершен", Toast.LENGTH_SHORT).show();
            }
        });

        binding.toolbarAdmin.inflateMenu(R.menu.admin_top_menu);
        binding.toolbarAdmin.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_admin_logout) {
                sessionManager.clear();
                startActivity(new Intent(this, AuthActivity.class));
                finish();
                return true;
            }
            return false;
        });

        binding.btnUsers.setOnClickListener(v -> {
            showingUsers = true;
            updateToggleButtons();
            loadCurrentSection();
        });
        binding.btnOrders.setOnClickListener(v -> {
            showingUsers = false;
            updateToggleButtons();
            loadCurrentSection();
        });

        updateToggleButtons();
        loadCurrentSection();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCurrentSection();
    }

    private void updateToggleButtons() {
        binding.btnUsers.setBackgroundResource(showingUsers ? R.drawable.bg_primary_button : R.drawable.bg_secondary_button);
        binding.btnOrders.setBackgroundResource(showingUsers ? R.drawable.bg_secondary_button : R.drawable.bg_primary_button);
        binding.btnUsers.setTextColor(getColor(showingUsers ? R.color.white : R.color.text_primary));
        binding.btnOrders.setTextColor(getColor(showingUsers ? R.color.text_primary : R.color.white));
    }

    private void loadCurrentSection() {
        if (showingUsers) {
            java.util.List<UserEntity> users = dao.getAllUsers();
            userAdapter.submitList(users);
            binding.recyclerAdmin.setAdapter(userAdapter);
            binding.tvAdminEmpty.setVisibility(users.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
            binding.tvAdminEmpty.setText("Пользователей пока нет");
        } else {
            java.util.List<OrderEntity> orders = dao.getAllOrders();
            orderAdapter.submitList(orders);
            binding.recyclerAdmin.setAdapter(orderAdapter);
            binding.tvAdminEmpty.setVisibility(orders.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
            binding.tvAdminEmpty.setText("Заказов пока нет");
        }
    }

    private void confirmDeleteUser(UserEntity user) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить пользователя")
                .setMessage("Удалить пользователя " + user.name + "?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    dao.deleteUser(user);
                    loadCurrentSection();
                    Toast.makeText(this, "Пользователь удален", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}
