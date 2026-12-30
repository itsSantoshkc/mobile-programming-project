package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private static final String API_URL = "http://192.168.1.64:5000/api/books";

    private EditText etSearchQuery;
    private View btnSearch;
    private RecyclerView rvBooks;
    private TextView tvEmptyState;
    private DatabaseHelper databaseHelper;
    private List<Book> fullBookList;

    private RecyclerView.Adapter<BookViewHolder> bookAdapter;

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

        // Fetch Books initially from SQLite Database
        fullBookList = databaseHelper.getAllBooks();

        // Setup 2-column Grid RecyclerView
        rvBooks.setLayoutManager(new GridLayoutManager(this, 2));

        setupInlineAdapter();

        // Fetch fresh book data from backend API using Volley
        fetchBooksFromApi();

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

    private void setupInlineAdapter() {
        bookAdapter = new RecyclerView.Adapter<BookViewHolder>() {
            @NonNull
            @Override
            public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
                return new BookViewHolder(view);
            }

            @Override
            public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
                Book book = fullBookList.get(position);
                holder.tvTitle.setText(book.getTitle());
                holder.tvAuthor.setText("By " + book.getAuthor());
                holder.tvDate.setText("Published: " + book.getDate());

                Context context = holder.itemView.getContext();
                if (book.getImageName() != null && !book.getImageName().isEmpty()) {
                    int resId = context.getResources().getIdentifier(book.getImageName(), "drawable", context.getPackageName());
                    if (resId != 0) {
                        holder.ivCover.setImageResource(resId);
                    } else {
                        holder.ivCover.setImageResource(R.drawable.the_great_gatsby_cover);
                    }
                }

                holder.itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(HomeActivity.this, BookDetailActivity.class);
                    intent.putExtra("EXTRA_BOOK_ID", book.getId());
                    intent.putExtra("EXTRA_BOOK", book);
                    startActivity(intent);
                });
            }

            @Override
            public int getItemCount() {
                return fullBookList != null ? fullBookList.size() : 0;
            }
        };

        rvBooks.setAdapter(bookAdapter);
    }

    private void fetchBooksFromApi() {
        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                API_URL,
                response -> {
                    try {
                        List<Book> fetchedBooks = new ArrayList<>();
                        JSONArray jsonArray;
                        if (response.trim().startsWith("[")) {
                            jsonArray = new JSONArray(response);
                        } else {
                            JSONObject jsonObject = new JSONObject(response);
                            if (jsonObject.has("data")) {
                                jsonArray = jsonObject.getJSONArray("data");
                            } else if (jsonObject.has("books")) {
                                jsonArray = jsonObject.getJSONArray("books");
                            } else {
                                jsonArray = new JSONArray();
                            }
                        }

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);

                            // Book ID as String
                            String id = obj.optString("id", obj.optString("_id", String.valueOf(i + 1)));
                            String title = obj.optString("title", "Untitled");
                            String author = obj.optString("author", "Unknown Author");
                            String date = obj.optString("date", obj.optString("publishedDate", obj.optString("published_date", "N/A")));
                            String description = obj.optString("description", "");
                            String imageName = obj.optString("imageName", obj.optString("image_name", obj.optString("cover", obj.optString("image", ""))));

                            fetchedBooks.add(new Book(id, title, author, date, description, imageName));
                        }

                        if (!fetchedBooks.isEmpty()) {
                            fullBookList = fetchedBooks;
                            databaseHelper.saveBooks(fetchedBooks);
                            bookAdapter.notifyDataSetChanged();
                            updateEmptyStateView(fullBookList);
                        }
                    } catch (JSONException e) {
                        Log.e("HomeActivity", "JSON Parsing Error: " + e.getMessage());
                    }
                },
                error -> Log.e("HomeActivity", "Volley Error: " + error.toString())
        );

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }

    private void performSearch() {
        String query = etSearchQuery.getText().toString().trim();
        if (query.isEmpty()) {
            fullBookList = databaseHelper.getAllBooks();
        } else {
            fullBookList = databaseHelper.searchBooks(query);
        }

        bookAdapter.notifyDataSetChanged();
        updateEmptyStateView(fullBookList);
    }

    private void updateEmptyStateView(List<Book> list) {
        if (list == null || list.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvBooks.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvBooks.setVisibility(View.VISIBLE);
        }
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvAuthor, tvDate;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivBookCover);
            tvTitle = itemView.findViewById(R.id.tvBookTitle);
            tvAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvDate = itemView.findViewById(R.id.tvBookDate);
        }
    }
}
