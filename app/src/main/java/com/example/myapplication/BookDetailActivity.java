package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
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

public class BookDetailActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private ImageView ivHeaderBackground;
    private ImageView ivCoverPage;
    private TextView tvDetailTitle;
    private TextView tvDetailAuthor;
    private TextView tvBookDescription;
    private TextView tvReadMore;
    private Button btnReadNow;
    private ImageButton btnDownload;
    private RecyclerView rvMoreBooks;

    private boolean isExpanded = false;
    private String currentBookId;

    private List<Book> moreBooksList = new ArrayList<>();
    private RecyclerView.Adapter<BookViewHolder> moreBooksAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        // Bind Views
        btnBack = findViewById(R.id.btnBack);
        ivHeaderBackground = findViewById(R.id.ivHeaderBackground);
        ivCoverPage = findViewById(R.id.ivCoverPage);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailAuthor = findViewById(R.id.tvDetailAuthor);
        tvBookDescription = findViewById(R.id.tvBookDescription);
        tvReadMore = findViewById(R.id.tvReadMore);
        btnReadNow = findViewById(R.id.btnReadNow);
        btnDownload = findViewById(R.id.btnDownload);
        rvMoreBooks = findViewById(R.id.rvMoreBooks);

        // Back Button Click Listener
        btnBack.setOnClickListener(v -> finish());

        // Receive Book object or Book ID from Intent
        Book passedBook = (Book) getIntent().getSerializableExtra("EXTRA_BOOK");
        String passedId = getIntent().getStringExtra("EXTRA_BOOK_ID");

        if (passedBook != null) {
            currentBookId = passedBook.getId();
            displayBookDetails(passedBook);
        } else if (passedId != null) {
            currentBookId = passedId;
        }

        // Fetch latest book detail from backend API trying candidate URLs (/api/books/:id)
        if (currentBookId != null && !currentBookId.isEmpty()) {
            fetchBookDetailFromApiCandidate(currentBookId, 0);
        }

        // Handle Read More / Read Less toggling
        tvReadMore.setOnClickListener(v -> {
            if (isExpanded) {
                tvBookDescription.setMaxLines(4);
                tvReadMore.setText("Read More");
                isExpanded = false;
            } else {
                tvBookDescription.setMaxLines(Integer.MAX_VALUE);
                tvReadMore.setText("Read Less");
                isExpanded = true;
            }
        });

        // Button Listeners
        btnReadNow.setOnClickListener(v -> {
            String title = tvDetailTitle.getText().toString();
            Toast.makeText(BookDetailActivity.this, "Reading " + title + "...", Toast.LENGTH_SHORT).show();
        });

        btnDownload.setOnClickListener(v -> {
            String title = tvDetailTitle.getText().toString();
            Toast.makeText(BookDetailActivity.this, "Downloading " + title + "...", Toast.LENGTH_SHORT).show();
        });

        // Setup "More Books" 2 Columns x 3 Rows Grid using Volley
        setupMoreBooksGrid();
        fetchMoreBooksFromApiCandidate(0);
    }

    private void displayBookDetails(Book book) {
        tvDetailTitle.setText(book.getTitle());
        tvDetailAuthor.setText("By " + book.getAuthor());
        if (book.getDescription() != null && !book.getDescription().isEmpty()) {
            tvBookDescription.setText(book.getDescription());
        }

        ImageHelper.loadImage(this, book.getImageName(), ivCoverPage, R.drawable.the_great_gatsby_cover);
        ImageHelper.loadImage(this, book.getImageName(), ivHeaderBackground, R.drawable.the_great_gatsby_cover);
    }

    private void fetchBookDetailFromApiCandidate(String bookId, int index) {
        if (index >= ApiConfig.BASE_URLS.length) return;

        String targetUrl = ApiConfig.getBookDetailUrl(index, bookId);

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                targetUrl,
                response -> {
                    try {
                        JSONObject obj;
                        if (response.trim().startsWith("[")) {
                            JSONArray arr = new JSONArray(response);
                            if (arr.length() > 0) {
                                obj = arr.getJSONObject(0);
                            } else {
                                return;
                            }
                        } else {
                            JSONObject jsonObject = new JSONObject(response);
                            if (jsonObject.has("data")) {
                                obj = jsonObject.getJSONObject("data");
                            } else if (jsonObject.has("book")) {
                                obj = jsonObject.getJSONObject("book");
                            } else {
                                obj = jsonObject;
                            }
                        }

                        String id = obj.optString("_id", obj.optString("id", bookId));
                        String title = obj.optString("title", tvDetailTitle.getText().toString());
                        String author = obj.optString("author", tvDetailAuthor.getText().toString());
                        String date = obj.optString("published_date", obj.optString("date", obj.optString("publishedDate", "")));
                        String description = obj.optString("desc", obj.optString("description", tvBookDescription.getText().toString()));
                        String imageName = obj.optString("image_url", obj.optString("imageName", obj.optString("cover", obj.optString("image", ""))));

                        Book updatedBook = new Book(id, title, author, date, description, imageName);
                        displayBookDetails(updatedBook);
                    } catch (JSONException e) {
                        Log.e("BookDetailActivity", "JSON Parse Error: " + e.getMessage());
                        fetchBookDetailFromApiCandidate(bookId, index + 1);
                    }
                },
                error -> {
                    Log.w("BookDetailActivity", "Failed URL: " + targetUrl);
                    fetchBookDetailFromApiCandidate(bookId, index + 1);
                }
        );

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }

    private void setupMoreBooksGrid() {
        rvMoreBooks.setLayoutManager(new GridLayoutManager(this, 2));

        moreBooksAdapter = new RecyclerView.Adapter<BookViewHolder>() {
            @NonNull
            @Override
            public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
                return new BookViewHolder(view);
            }

            @Override
            public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
                Book book = moreBooksList.get(position);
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
                    Intent intent = new Intent(BookDetailActivity.this, BookDetailActivity.class);
                    intent.putExtra("EXTRA_BOOK_ID", book.getId());
                    intent.putExtra("EXTRA_BOOK", book);
                    startActivity(intent);
                });
            }

            @Override
            public int getItemCount() {
                return moreBooksList != null ? moreBooksList.size() : 0;
            }
        };

        rvMoreBooks.setAdapter(moreBooksAdapter);
    }

    private void fetchMoreBooksFromApiCandidate(int index) {
        if (index >= ApiConfig.BASE_URLS.length) return;

        String targetUrl = ApiConfig.getBooksUrl(index);

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                targetUrl,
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
                            String id = obj.optString("_id", obj.optString("id", String.valueOf(i + 1)));

                            // Skip current book
                            if (currentBookId != null && currentBookId.equals(id)) {
                                continue;
                            }

                            String title = obj.optString("title", "Untitled");
                            String author = obj.optString("author", "Unknown Author");
                            String date = obj.optString("published_date", obj.optString("date", obj.optString("publishedDate", "N/A")));
                            String description = obj.optString("desc", obj.optString("description", ""));
                            String imageName = obj.optString("image_url", obj.optString("imageName", obj.optString("cover", obj.optString("image", ""))));

                            fetchedBooks.add(new Book(id, title, author, date, description, imageName));
                        }

                        if (fetchedBooks.size() > 6) {
                            moreBooksList = fetchedBooks.subList(0, 6);
                        } else {
                            moreBooksList = fetchedBooks;
                        }

                        moreBooksAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Log.e("BookDetailActivity", "JSON Error: " + e.getMessage());
                        fetchMoreBooksFromApiCandidate(index + 1);
                    }
                },
                error -> fetchMoreBooksFromApiCandidate(index + 1)
        );

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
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
