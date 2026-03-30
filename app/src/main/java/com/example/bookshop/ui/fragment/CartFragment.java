package com.example.bookshop.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bookshop.data.AppDatabase;
import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.data.CartBookItem;
import com.example.bookshop.data.CartItemEntity;
import com.example.bookshop.data.OrderEntity;
import com.example.bookshop.data.OrderItemEntity;
import com.example.bookshop.databinding.DialogCheckoutBinding;
import com.example.bookshop.databinding.FragmentCartBinding;
import com.example.bookshop.ui.adapter.CartAdapter;
import com.example.bookshop.util.ResourceUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment {
    private FragmentCartBinding binding;
    private BookShopDao dao;
    private CartAdapter adapter;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        dao = AppDatabase.getInstance(requireContext()).bookShopDao();
        userId = new com.example.bookshop.util.SessionManager(requireContext()).getUserId();

        adapter = new CartAdapter(new CartAdapter.CartActionListener() {
            @Override
            public void onIncrease(CartBookItem item) {
                CartItemEntity entity = dao.getCartItem(userId, item.bookId);
                if (entity != null) {
                    entity.quantity += 1;
                    dao.updateCartItem(entity);
                    loadCart();
                }
            }

            @Override
            public void onDecrease(CartBookItem item) {
                CartItemEntity entity = dao.getCartItem(userId, item.bookId);
                if (entity != null) {
                    entity.quantity -= 1;
                    if (entity.quantity <= 0) {
                        dao.deleteCartItem(entity);
                    } else {
                        dao.updateCartItem(entity);
                    }
                    loadCart();
                }
            }
        });

        binding.recyclerCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCart.setAdapter(adapter);
        binding.btnCheckout.setOnClickListener(v -> showCheckoutDialog());
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        List<CartBookItem> items = dao.getCartBooks(userId);
        adapter.submitList(items);
        binding.tvEmptyCart.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        Double total = dao.getCartTotal(userId);
        binding.tvCartTotal.setText("Итого: " + ResourceUtils.formatPrice(total == null ? 0 : total));
    }

    private void showCheckoutDialog() {
        List<CartBookItem> cartItems = dao.getCartBooks(userId);
        if (cartItems.isEmpty()) {
            Toast.makeText(requireContext(), "Добавьте книги в корзину", Toast.LENGTH_SHORT).show();
            return;
        }

        DialogCheckoutBinding dialogBinding = DialogCheckoutBinding.inflate(getLayoutInflater());
        Double total = dao.getCartTotal(userId);
        dialogBinding.tvCheckoutTotal.setText("Сумма заказа: " + ResourceUtils.formatPrice(total == null ? 0 : total));

        ArrayAdapter<CharSequence> paymentAdapter = ArrayAdapter.createFromResource(
                requireContext(), com.example.bookshop.R.array.payment_methods, android.R.layout.simple_spinner_item
        );
        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerPayment.setAdapter(paymentAdapter);

        ArrayAdapter<CharSequence> deliveryAdapter = ArrayAdapter.createFromResource(
                requireContext(), com.example.bookshop.R.array.delivery_methods, android.R.layout.simple_spinner_item
        );
        deliveryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerDelivery.setAdapter(deliveryAdapter);

        new AlertDialog.Builder(requireContext())
                .setTitle("Оформление заказа")
                .setView(dialogBinding.getRoot())
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Подтвердить", (dialog, which) -> createOrder(
                        cartItems,
                        dialogBinding.spinnerPayment.getSelectedItem().toString(),
                        dialogBinding.spinnerDelivery.getSelectedItem().toString()
                ))
                .show();
    }

    private void createOrder(List<CartBookItem> cartItems, String payment, String delivery) {
        double total = dao.getCartTotal(userId) == null ? 0 : dao.getCartTotal(userId);
        String createdAt = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
        long orderId = dao.insertOrder(new OrderEntity(userId, total, payment, delivery, "Ожидается", createdAt));

        List<OrderItemEntity> orderItems = new ArrayList<>();
        for (CartBookItem item : cartItems) {
            orderItems.add(new OrderItemEntity(orderId, item.bookId, item.title, item.price, item.quantity));
        }

        dao.insertOrderItems(orderItems);
        dao.clearCart(userId);
        Toast.makeText(requireContext(), "Заказ отправлен в обработку", Toast.LENGTH_SHORT).show();
        loadCart();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
