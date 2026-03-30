package com.example.bookshop.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bookshop.data.AppDatabase;
import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.data.UserEntity;
import com.example.bookshop.databinding.ActivityAuthBinding;
import com.example.bookshop.util.SessionManager;

public class AuthActivity extends AppCompatActivity {
    private ActivityAuthBinding binding;
    private BookShopDao dao;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dao = AppDatabase.getInstance(this).bookShopDao();
        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            UserEntity user = dao.getUserById(sessionManager.getUserId());
            if (user != null) {
                openNextScreen(user);
                return;
            }
            sessionManager.clear();
        }

        binding.btnShowLogin.setOnClickListener(v -> showLogin());
        binding.btnShowRegister.setOnClickListener(v -> showRegister());
        binding.btnLogin.setOnClickListener(v -> login());
        binding.btnRegister.setOnClickListener(v -> register());
    }

    private void showLogin() {
        binding.loginContainer.setVisibility(android.view.View.VISIBLE);
        binding.registerContainer.setVisibility(android.view.View.GONE);
        binding.btnShowLogin.setBackgroundResource(com.example.bookshop.R.drawable.bg_primary_button);
        binding.btnShowRegister.setBackgroundResource(com.example.bookshop.R.drawable.bg_secondary_button);
        binding.btnShowLogin.setTextColor(getColor(com.example.bookshop.R.color.white));
        binding.btnShowRegister.setTextColor(getColor(com.example.bookshop.R.color.text_primary));
    }

    private void showRegister() {
        binding.loginContainer.setVisibility(android.view.View.GONE);
        binding.registerContainer.setVisibility(android.view.View.VISIBLE);
        binding.btnShowRegister.setBackgroundResource(com.example.bookshop.R.drawable.bg_primary_button);
        binding.btnShowLogin.setBackgroundResource(com.example.bookshop.R.drawable.bg_secondary_button);
        binding.btnShowRegister.setTextColor(getColor(com.example.bookshop.R.color.white));
        binding.btnShowLogin.setTextColor(getColor(com.example.bookshop.R.color.text_primary));
    }

    private void login() {
        String email = binding.etLoginEmail.getText().toString().trim();
        String password = binding.etLoginPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Введите почту и пароль", Toast.LENGTH_SHORT).show();
            return;
        }

        UserEntity user = dao.login(email, password);
        if (user == null) {
            Toast.makeText(this, "Неверные данные для входа", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.saveSession(user.id, user.isAdmin);
        openNextScreen(user);
    }

    private void register() {
        String name = binding.etRegisterName.getText().toString().trim();
        String email = binding.etRegisterEmail.getText().toString().trim();
        String phone = binding.etRegisterPhone.getText().toString().trim();
        String password = binding.etRegisterPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Заполните все поля регистрации", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dao.getUserByEmail(email) != null) {
            Toast.makeText(this, "Пользователь с такой почтой уже существует", Toast.LENGTH_SHORT).show();
            return;
        }

        long userId = dao.insertUser(new UserEntity(name, email, phone, password, false));
        if (userId == -1) {
            Toast.makeText(this, "Не удалось зарегистрировать пользователя", Toast.LENGTH_SHORT).show();
            return;
        }

        UserEntity user = dao.getUserByEmail(email);
        if (user == null) {
            Toast.makeText(this, "Регистрация выполнена, но вход не открыт", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.saveSession(user.id, false);
        Toast.makeText(this, "Регистрация успешна", Toast.LENGTH_SHORT).show();
        openNextScreen(user);
    }

    private void openNextScreen(UserEntity user) {
        Intent intent = new Intent(this, user.isAdmin ? AdminActivity.class : MainActivity.class);
        startActivity(intent);
        finish();
    }
}
