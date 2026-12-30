package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private EditText etSearchQuery;
    private RecyclerView rvBooks;
    private TextView tvEmptyState;

    private final List<Book> fullBookList = new ArrayList<>();
    private final List<Book> displayedList = new ArrayList<>();
    private BookGridAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        etSearchQuery = findViewById(R.id.etSearchQuery);
        View btnSearch = findViewById(R.id.btnSearch);
        rvBooks = findViewById(R.id.rvBooks);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        rvBooks.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new BookGridAdapter(displayedList);
        rvBooks.setAdapter(adapter);

        loadBooksFromBackend();

        btnSearch.setOnClickListener(v -> performSearch());
        etSearchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { performSearch(); }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadBooksFromBackend() {
        NetworkManager.fetchBooks(this, 0, new NetworkManager.BookListCallback() {
            @Override
            public void onSuccess(List<Book> books) {
                fullBookList.clear();
                fullBookList.addAll(books);
                performSearch();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(HomeActivity.this, message, Toast.LENGTH_SHORT).show();
                updateEmptyState();
            }
        });
    }

    private void performSearch() {
        String query = etSearchQuery.getText().toString().trim().toLowerCase();
        displayedList.clear();

        if (query.isEmpty()) {
            displayedList.addAll(fullBookList);
        } else {
            for (Book book : fullBookList) {
                if ((book.getTitle() != null && book.getTitle().toLowerCase().contains(query)) ||
                        (book.getAuthor() != null && book.getAuthor().toLowerCase().contains(query))) {
                    displayedList.add(book);
                }
            }
        }

        adapter.updateBooks(displayedList);
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (displayedList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvBooks.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvBooks.setVisibility(View.VISIBLE);
        }
    }
}
