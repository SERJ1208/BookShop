package com.example.bookshop.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bookshop.data.AppDatabase;
import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.databinding.FragmentGenresBinding;
import com.example.bookshop.ui.MainActivity;
import com.example.bookshop.ui.adapter.BookAdapter;
import com.example.bookshop.ui.adapter.GenreAdapter;

import java.util.List;

public class GenresFragment extends Fragment {
    private FragmentGenresBinding binding;
    private BookShopDao dao;
    private GenreAdapter genreAdapter;
    private BookAdapter bookAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGenresBinding.inflate(inflater, container, false);
        dao = AppDatabase.getInstance(requireContext()).bookShopDao();

        genreAdapter = new GenreAdapter(genre -> loadBooksByGenre(genre));
        bookAdapter = new BookAdapter(book -> ((MainActivity) requireActivity()).openBookDetails(book.id));

        binding.recyclerGenres.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.recyclerGenres.setAdapter(genreAdapter);

        binding.recyclerGenreBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerGenreBooks.setAdapter(bookAdapter);

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        List<String> genres = dao.getGenres();
        genreAdapter.submitList(genres);
        if (!genres.isEmpty()) {
            genreAdapter.setSelectedGenre(genres.get(0));
            loadBooksByGenre(genres.get(0));
        }
    }

    private void loadBooksByGenre(String genre) {
        genreAdapter.setSelectedGenre(genre);
        bookAdapter.submitList(dao.getBooksByGenre(genre));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
