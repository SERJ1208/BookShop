package com.example.bookshop.ui.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bookshop.R;
import com.example.bookshop.data.AppDatabase;
import com.example.bookshop.data.BookEntity;
import com.example.bookshop.data.BookShopDao;
import com.example.bookshop.databinding.FragmentHomeBinding;
import com.example.bookshop.ui.MainActivity;
import com.example.bookshop.ui.adapter.BookAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private BookShopDao dao;
    private BookAdapter adapter;
    private final List<BookEntity> allBooks = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        dao = AppDatabase.getInstance(requireContext()).bookShopDao();

        adapter = new BookAdapter(book -> ((MainActivity) requireActivity()).openBookDetails(book.id));
        binding.recyclerBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerBooks.setAdapter(adapter);

        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.home_sort_options, android.R.layout.simple_spinner_item
        );
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerSort.setAdapter(sortAdapter);
        binding.spinnerSort.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        allBooks.clear();
        allBooks.addAll(dao.getAllBooks());
        applyFilters();
    }

    private void applyFilters() {
        if (binding == null) {
            return;
        }

        String query = binding.etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<BookEntity> filtered = new ArrayList<>();

        for (BookEntity book : allBooks) {
            String searchable = (book.title + " " + book.author + " " + book.genre).toLowerCase(Locale.ROOT);
            if (query.isEmpty() || searchable.contains(query)) {
                filtered.add(book);
            }
        }

        int selectedSort = binding.spinnerSort.getSelectedItemPosition();
        if (selectedSort == 1) {
            filtered.sort(Comparator.comparingDouble(book -> book.price));
        } else if (selectedSort == 2) {
            filtered.sort((first, second) -> Double.compare(second.price, first.price));
        } else if (selectedSort == 3) {
            filtered.sort(Comparator.comparingDouble(book -> book.rating));
        } else if (selectedSort == 4) {
            filtered.sort((first, second) -> Float.compare(second.rating, first.rating));
        } else {
            Collections.sort(filtered, Comparator.comparing(book -> book.title));
        }

        adapter.submitList(filtered);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
