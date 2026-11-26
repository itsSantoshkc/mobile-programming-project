package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private EditText etSearchQuery;
    private View btnSearch;
    private RecyclerView rvBooks;
    private TextView tvEmptyState;

    private BookAdapter bookAdapter;
    private DatabaseHelper databaseHelper;
    private List<Book> fullBookList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        databaseHelper = new DatabaseHelper(this);
        databaseHelper.ensureBooksPopulated();

        // Bind Views
        etSearchQuery = findViewById(R.id.etSearchQuery);
        btnSearch = findViewById(R.id.btnSearch);
        rvBooks = findViewById(R.id.rvBooks);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        // Fetch Books from SQLite Database
        fullBookList = databaseHelper.getAllBooks();

        // Setup 2-column Grid RecyclerView
        rvBooks.setLayoutManager(new GridLayoutManager(this, 2));
        bookAdapter = new BookAdapter(new ArrayList<>(fullBookList), book -> {
            Intent intent = new Intent(HomeActivity.this, BookDetailActivity.class);
            intent.putExtra("EXTRA_BOOK", book);
            startActivity(intent);
        });
        rvBooks.setAdapter(bookAdapter);

        // Search Button click listener
        btnSearch.setOnClickListener(v -> performSearch());

        // Real-time search filter listener as user types
        etSearchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void performSearch() {
        String query = etSearchQuery.getText().toString().trim();
        List<Book> filteredList;

        if (query.isEmpty()) {
            filteredList = databaseHelper.getAllBooks();
        } else {
            filteredList = databaseHelper.searchBooks(query);
        }

        bookAdapter.updateList(filteredList);

        if (filteredList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvBooks.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvBooks.setVisibility(View.VISIBLE);
        }
    }
}
