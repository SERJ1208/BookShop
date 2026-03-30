package com.example.bookshop.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.bookshop.R;
import com.example.bookshop.databinding.ActivityMainBinding;
import com.example.bookshop.ui.fragment.CartFragment;
import com.example.bookshop.ui.fragment.GenresFragment;
import com.example.bookshop.ui.fragment.HomeFragment;
import com.example.bookshop.ui.fragment.ProfileFragment;
import com.example.bookshop.util.SessionManager;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            openAuth();
            return;
        }
        if (sessionManager.isAdmin()) {
            startActivity(new Intent(this, AdminActivity.class));
            finish();
            return;
        }

        binding.toolbar.setOnMenuItemClickListener(item -> handleMenu(item.getItemId()));
        binding.bottomNavigation.setOnItemSelectedListener(this::onNavigationSelected);

        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.menu_home);
        }
    }

    private boolean onNavigationSelected(@NonNull android.view.MenuItem item) {
        Fragment fragment;
        String title;

        if (item.getItemId() == R.id.menu_genres) {
            fragment = new GenresFragment();
            title = getString(R.string.genres);
        } else if (item.getItemId() == R.id.menu_cart) {
            fragment = new CartFragment();
            title = getString(R.string.cart);
        } else if (item.getItemId() == R.id.menu_profile) {
            fragment = new ProfileFragment();
            title = getString(R.string.profile);
        } else {
            fragment = new HomeFragment();
            title = getString(R.string.home);
        }

        binding.toolbar.setTitle(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
        return true;
    }

    private boolean handleMenu(int itemId) {
        if (itemId == R.id.action_contacts) {
            showDialog("Контакты", "Телефон: +7 900 123-45-67\nПочта: support@bookshop.ru");
            return true;
        }
        if (itemId == R.id.action_about) {
            showDialog("О нас", "BookShop - учебное приложение интернет-магазина книг для курсовой работы.");
            return true;
        }
        if (itemId == R.id.action_logout) {
            sessionManager.clear();
            openAuth();
            return true;
        }
        return false;
    }

    private void showDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void openAuth() {
        startActivity(new Intent(this, AuthActivity.class));
        finish();
    }

    public void openBookDetails(long bookId) {
        Intent intent = new Intent(this, BookDetailActivity.class);
        intent.putExtra(BookDetailActivity.EXTRA_BOOK_ID, bookId);
        startActivity(intent);
    }

    public void openCartTab() {
        binding.bottomNavigation.setSelectedItemId(R.id.menu_cart);
    }
}
