package com.example.bookshop.util;

import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.data.CartItemEntity;
import com.example.bookshop.data.FavoriteEntity;

public class ShopActions {
    public static void addBookToCart(BookShopDao dao, long userId, long bookId) {
        CartItemEntity existing = dao.getCartItem(userId, bookId);
        if (existing == null) {
            dao.insertCartItem(new CartItemEntity(userId, bookId, 1));
        } else {
            existing.quantity += 1;
            dao.updateCartItem(existing);
        }
    }

    public static boolean toggleFavorite(BookShopDao dao, long userId, long bookId) {
        boolean isFavorite = dao.isFavorite(userId, bookId) > 0;
        if (isFavorite) {
            dao.removeFavorite(userId, bookId);
            return false;
        } else {
            dao.addFavorite(new FavoriteEntity(userId, bookId));
            return true;
        }
    }
}
