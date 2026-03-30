package com.example.bookshop.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bookshop.R;
import com.example.bookshop.data.AppDatabase;
import com.example.bookshop.data.BookEntity;
import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.data.ReviewEntity;
import com.example.bookshop.databinding.ActivityBookDetailBinding;
import com.example.bookshop.ui.adapter.ReviewAdapter;
import com.example.bookshop.util.ResourceUtils;
import com.example.bookshop.util.SessionManager;
import com.example.bookshop.util.ShopActions;

public class BookDetailActivity extends AppCompatActivity {
    public static final String EXTRA_BOOK_ID = "extra_book_id";

    private ActivityBookDetailBinding binding;
    private BookShopDao dao;
    private SessionManager sessionManager;
    private ReviewAdapter reviewAdapter;
    private long bookId;
    private long userId;
    private BookEntity book;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dao = AppDatabase.getInstance(this).bookShopDao();
        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();
        bookId = getIntent().getLongExtra(EXTRA_BOOK_ID, -1L);

        if (bookId == -1L || userId == -1L) {
            finish();
            return;
        }

        reviewAdapter = new ReviewAdapter();
        binding.recyclerReviews.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerReviews.setAdapter(reviewAdapter);

        binding.toolbarDetail.setNavigationIcon(R.drawable.ic_arrow_back);
        binding.toolbarDetail.setNavigationOnClickListener(v -> finish());

        binding.btnAddToCart.setOnClickListener(v -> {
            ShopActions.addBookToCart(dao, userId, bookId);
            Toast.makeText(this, "Книга добавлена в корзину", Toast.LENGTH_SHORT).show();
        });

        binding.btnAddToFavorite.setOnClickListener(v -> {
            boolean favorite = ShopActions.toggleFavorite(dao, userId, bookId);
            updateFavoriteButton();
            Toast.makeText(this, favorite ? "Книга добавлена в избранное" : "Книга удалена из избранного", Toast.LENGTH_SHORT).show();
        });

        binding.btnSaveReview.setOnClickListener(v -> saveReview());
        loadBook();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBook();
    }

    private void loadBook() {
        book = dao.getBookById(bookId);
        if (book == null) {
            finish();
            return;
        }

        binding.imageBook.setImageResource(ResourceUtils.resolveBookImage(this, book.imageName));
        binding.tvTitle.setText(book.title);
        binding.tvAuthor.setText("Автор: " + book.author);
        binding.tvPrice.setText(ResourceUtils.formatPrice(book.price));
        binding.tvGenre.setText("Жанр: " + book.genre);
        binding.tvRating.setText("Рейтинг: " + book.rating);
        binding.tvDescription.setText(book.fullDescription);
        updateFavoriteButton();
        loadUserReview();
        reviewAdapter.submitList(dao.getReviewsForBook(bookId));
    }

    private void updateFavoriteButton() {
        boolean isFavorite = dao.isFavorite(userId, bookId) > 0;
        binding.btnAddToFavorite.setText(isFavorite ? "Убрать из избранного" : "В избранное");
    }

    private void loadUserReview() {
        ReviewEntity review = dao.getUserReview(userId, bookId);
        if (review != null) {
            binding.ratingBar.setRating(review.rating);
            binding.etReview.setText(review.comment);
        } else {
            binding.ratingBar.setRating(0f);
            binding.etReview.setText("");
        }
    }

    private void saveReview() {
        float rating = binding.ratingBar.getRating();
        String comment = binding.etReview.getText().toString().trim();

        if (rating <= 0f) {
            Toast.makeText(this, "Поставьте оценку книге", Toast.LENGTH_SHORT).show();
            return;
        }

        ReviewEntity existing = dao.getUserReview(userId, bookId);
        if (existing == null) {
            dao.insertReview(new ReviewEntity(userId, bookId, rating, comment));
        } else {
            existing.rating = rating;
            existing.comment = TextUtils.isEmpty(comment) ? "" : comment;
            dao.updateReview(existing);
        }

        Float average = dao.getAverageReviewRating(bookId);
        if (average != null) {
            dao.updateBookRating(bookId, average);
        }

        Toast.makeText(this, "Отзыв сохранен", Toast.LENGTH_SHORT).show();
        loadBook();
    }
}
