package com.example.bookshop.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BookShopDao {
    @Query("SELECT COUNT(*) FROM books")
    int getBookCount();

    @Query("SELECT COUNT(*) FROM users")
    int getUserCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBooks(List<BookEntity> books);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertUser(UserEntity user);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    UserEntity login(String email, String password);

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    UserEntity getUserById(long id);

    @Query("SELECT * FROM users ORDER BY isAdmin DESC, name ASC")
    List<UserEntity> getAllUsers();

    @Delete
    void deleteUser(UserEntity user);

    @Query("SELECT * FROM books ORDER BY title ASC")
    List<BookEntity> getAllBooks();

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    BookEntity getBookById(long bookId);

    @Query("SELECT * FROM books WHERE genre = :genre ORDER BY title ASC")
    List<BookEntity> getBooksByGenre(String genre);

    @Query("SELECT DISTINCT genre FROM books ORDER BY genre ASC")
    List<String> getGenres();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void addFavorite(FavoriteEntity favorite);

    @Query("DELETE FROM favorites WHERE userId = :userId AND bookId = :bookId")
    void removeFavorite(long userId, long bookId);

    @Query("SELECT COUNT(*) FROM favorites WHERE userId = :userId AND bookId = :bookId")
    int isFavorite(long userId, long bookId);

    @Query("SELECT books.* FROM books INNER JOIN favorites ON books.id = favorites.bookId WHERE favorites.userId = :userId ORDER BY books.title ASC")
    List<BookEntity> getFavoriteBooks(long userId);

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND bookId = :bookId LIMIT 1")
    CartItemEntity getCartItem(long userId, long bookId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertCartItem(CartItemEntity item);

    @Update
    void updateCartItem(CartItemEntity item);

    @Delete
    void deleteCartItem(CartItemEntity item);

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    void clearCart(long userId);

    @Query("SELECT cart_items.id AS cartId, books.id AS bookId, books.title AS title, books.author AS author, books.price AS price, books.imageName AS imageName, cart_items.quantity AS quantity FROM cart_items INNER JOIN books ON books.id = cart_items.bookId WHERE cart_items.userId = :userId ORDER BY books.title ASC")
    List<CartBookItem> getCartBooks(long userId);

    @Query("SELECT SUM(books.price * cart_items.quantity) FROM cart_items INNER JOIN books ON books.id = cart_items.bookId WHERE cart_items.userId = :userId")
    Double getCartTotal(long userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertReview(ReviewEntity review);

    @Update
    void updateReview(ReviewEntity review);

    @Query("SELECT * FROM reviews WHERE userId = :userId AND bookId = :bookId LIMIT 1")
    ReviewEntity getUserReview(long userId, long bookId);

    @Query("SELECT reviews.id AS reviewId, users.name AS userName, reviews.rating AS rating, reviews.comment AS comment FROM reviews INNER JOIN users ON users.id = reviews.userId WHERE reviews.bookId = :bookId ORDER BY reviews.id DESC")
    List<ReviewItem> getReviewsForBook(long bookId);

    @Query("SELECT AVG(rating) FROM reviews WHERE bookId = :bookId")
    Float getAverageReviewRating(long bookId);

    @Query("UPDATE books SET rating = :rating WHERE id = :bookId")
    void updateBookRating(long bookId, float rating);

    @Insert
    long insertOrder(OrderEntity order);

    @Insert
    void insertOrderItems(List<OrderItemEntity> items);

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY id DESC")
    List<OrderEntity> getOrdersForUser(long userId);

    @Query("SELECT * FROM orders ORDER BY id DESC")
    List<OrderEntity> getAllOrders();

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    List<OrderItemEntity> getOrderItems(long orderId);

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    void updateOrderStatus(long orderId, String status);
}
