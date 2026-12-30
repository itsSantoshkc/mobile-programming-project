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
import android.widget.Toast;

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

    private EditText etSearchQuery;
    private View btnSearch;
    private RecyclerView rvBooks;
    private TextView tvEmptyState;

    private List<Book> fullBookList = new ArrayList<>();
    private List<Book> displayedList = new ArrayList<>();
    private RecyclerView.Adapter<BookViewHolder> bookAdapter;

    private int urlIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Bind Views
        etSearchQuery = findViewById(R.id.etSearchQuery);
        btnSearch = findViewById(R.id.btnSearch);
        rvBooks = findViewById(R.id.rvBooks);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        // Setup 2-column Grid RecyclerView
        rvBooks.setLayoutManager(new GridLayoutManager(this, 2));

        setupAdapter();

        // Fetch book data from backend API trying candidate URLs
        fetchBooksFromApiCandidate(0);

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

    private void setupAdapter() {
        bookAdapter = new RecyclerView.Adapter<BookViewHolder>() {
            @NonNull
            @Override
            public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
                return new BookViewHolder(view);
            }

            @Override
            public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
                Book book = displayedList.get(position);
                holder.tvTitle.setText(book.getTitle());
                holder.tvAuthor.setText("By " + book.getAuthor());

                String rawDate = book.getDate();
                if (rawDate != null && rawDate.contains("T")) {
                    rawDate = rawDate.split("T")[0];
                }
                holder.tvDate.setText("Published: " + (rawDate != null ? rawDate : "N/A"));

                Context context = holder.itemView.getContext();
                ImageHelper.loadImage(context, book.getImageName(), holder.ivCover, R.drawable.the_great_gatsby_cover);

                holder.itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(HomeActivity.this, BookDetailActivity.class);
                    intent.putExtra("EXTRA_BOOK_ID", book.getId());
                    intent.putExtra("EXTRA_BOOK", book);
                    startActivity(intent);
                });
            }

            @Override
            public int getItemCount() {
                return displayedList != null ? displayedList.size() : 0;
            }
        };

        rvBooks.setAdapter(bookAdapter);
    }

    private void fetchBooksFromApiCandidate(int index) {
        if (index >= ApiConfig.BASE_URLS.length) {
            Log.e("HomeActivity", "All candidate API URLs failed.");
            Toast.makeText(HomeActivity.this, "Could not connect to backend server at port 5000", Toast.LENGTH_LONG).show();
            updateEmptyStateView(displayedList);
            return;
        }

        String targetUrl = ApiConfig.BASE_URLS[index];
        Log.d("HomeActivity", "Trying backend URL: " + targetUrl);

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                targetUrl,
                response -> {
                    try {
                        urlIndex = index; // Save working URL index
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

                            String id = obj.optString("_id", obj.optString("id", String.valueOf(i + 1)));
                            String title = obj.optString("title", "Untitled");
                            String author = obj.optString("author", "Unknown Author");
                            String date = obj.optString("published_date", obj.optString("date", obj.optString("publishedDate", "N/A")));
                            String description = obj.optString("desc", obj.optString("description", ""));
                            String imageName = obj.optString("image_url", obj.optString("imageName", obj.optString("cover", obj.optString("image", ""))));

                            fetchedBooks.add(new Book(id, title, author, date, description, imageName));
                        }

                        fullBookList = fetchedBooks;
                        displayedList = new ArrayList<>(fullBookList);
                        bookAdapter.notifyDataSetChanged();
                        updateEmptyStateView(displayedList);

                    } catch (JSONException e) {
                        Log.e("HomeActivity", "JSON Parsing Error: " + e.getMessage());
                        fetchBooksFromApiCandidate(index + 1);
                    }
                },
                error -> {
                    Log.w("HomeActivity", "Failed URL: " + targetUrl + ", error: " + error.toString());
                    fetchBooksFromApiCandidate(index + 1);
                }
        );

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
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

        bookAdapter.notifyDataSetChanged();
        updateEmptyStateView(displayedList);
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
