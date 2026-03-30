package com.example.bookshop.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bookshop.data.AppDatabase;
import com.example.bookshop.data.BookEntity;
import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.data.OrderEntity;
import com.example.bookshop.data.UserEntity;
import com.example.bookshop.databinding.FragmentProfileBinding;
import com.example.bookshop.ui.MainActivity;
import com.example.bookshop.ui.adapter.FavoriteAdapter;
import com.example.bookshop.ui.adapter.OrderAdapter;
import com.example.bookshop.util.ResourceUtils;
import com.example.bookshop.util.SessionManager;
import com.example.bookshop.util.ShopActions;

import java.util.List;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private BookShopDao dao;
    private long userId;
    private FavoriteAdapter favoriteAdapter;
    private OrderAdapter orderAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        dao = AppDatabase.getInstance(requireContext()).bookShopDao();
        userId = new SessionManager(requireContext()).getUserId();

        favoriteAdapter = new FavoriteAdapter(new FavoriteAdapter.FavoriteActionListener() {
            @Override
            public void onOpen(BookEntity book) {
                ((MainActivity) requireActivity()).openBookDetails(book.id);
            }

            @Override
            public void onAddToCart(BookEntity book) {
                ShopActions.addBookToCart(dao, userId, book.id);
                Toast.makeText(requireContext(), book.title + " добавлена в корзину", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onRemove(BookEntity book) {
                dao.removeFavorite(userId, book.id);
                loadProfile();
                Toast.makeText(requireContext(), "Книга убрана из избранного", Toast.LENGTH_SHORT).show();
            }
        });

        orderAdapter = new OrderAdapter(dao);

        binding.recyclerFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerFavorites.setAdapter(favoriteAdapter);

        binding.recyclerOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerOrders.setAdapter(orderAdapter);

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfile();
    }

    private void loadProfile() {
        UserEntity user = dao.getUserById(userId);
        if (user != null) {
            binding.tvProfileName.setText(user.name);
            binding.tvProfileEmail.setText("Почта: " + user.email);
            binding.tvProfilePhone.setText("Телефон: " + user.phone);
        }

        List<BookEntity> favorites = dao.getFavoriteBooks(userId);
        favoriteAdapter.submitList(favorites);
        binding.tvEmptyFavorites.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);

        List<OrderEntity> orders = dao.getOrdersForUser(userId);
        orderAdapter.submitList(orders);
        binding.tvEmptyOrders.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
