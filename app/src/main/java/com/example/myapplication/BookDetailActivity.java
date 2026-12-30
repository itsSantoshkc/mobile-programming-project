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

import java.util.List;

public class BookDetailActivity extends AppCompatActivity {

    private static final String BASE_API_URL = "http://192.168.1.64:5000/api/books/";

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
    private DatabaseHelper databaseHelper;

    private boolean isExpanded = false;
    private String currentBookId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        databaseHelper = new DatabaseHelper(this);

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

        // Fetch latest book detail from backend API using Volley (/api/books/:id)
        if (currentBookId != null && !currentBookId.isEmpty()) {
            fetchBookDetailFromApi(currentBookId);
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

        // Setup "More Books" 2 Columns x 3 Rows Grid using inline adapter
        setupMoreBooksGrid();
    }

    private void displayBookDetails(Book book) {
        tvDetailTitle.setText(book.getTitle());
        tvDetailAuthor.setText("By " + book.getAuthor());
        if (book.getDescription() != null && !book.getDescription().isEmpty()) {
            tvBookDescription.setText(book.getDescription());
        }

        if (book.getImageName() != null && !book.getImageName().isEmpty()) {
            int resId = getResources().getIdentifier(book.getImageName(), "drawable", getPackageName());
            if (resId != 0) {
                ivCoverPage.setImageResource(resId);
                ivHeaderBackground.setImageResource(resId);
            }
        }
    }

    private void fetchBookDetailFromApi(String bookId) {
        String url = BASE_API_URL + bookId;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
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
                            obj = new JSONObject(response);
                            if (obj.has("data")) {
                                obj = obj.getJSONObject("data");
                            } else if (obj.has("book")) {
                                obj = obj.getJSONObject("book");
                            }
                        }

                        String id = obj.optString("id", obj.optString("_id", bookId));
                        String title = obj.optString("title", tvDetailTitle.getText().toString());
                        String author = obj.optString("author", tvDetailAuthor.getText().toString());
                        String date = obj.optString("date", obj.optString("publishedDate", obj.optString("published_date", "")));
                        String description = obj.optString("description", tvBookDescription.getText().toString());
                        String imageName = obj.optString("imageName", obj.optString("image_name", obj.optString("cover", obj.optString("image", ""))));

                        Book updatedBook = new Book(id, title, author, date, description, imageName);
                        displayBookDetails(updatedBook);
                    } catch (JSONException e) {
                        Log.e("BookDetailActivity", "JSON Parse Error: " + e.getMessage());
                    }
                },
                error -> Log.e("BookDetailActivity", "Volley Error: " + error.toString())
        );

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }

    private void setupMoreBooksGrid() {
        rvMoreBooks.setLayoutManager(new GridLayoutManager(this, 2));
        List<Book> moreBooks = databaseHelper.getAllBooks();
        if (moreBooks.size() > 6) {
            moreBooks = moreBooks.subList(0, 6);
        }

        final List<Book> listToDisplay = moreBooks;

        RecyclerView.Adapter<BookViewHolder> adapter = new RecyclerView.Adapter<BookViewHolder>() {
            @NonNull
            @Override
            public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
                return new BookViewHolder(view);
            }

            @Override
            public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
                Book book = listToDisplay.get(position);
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
                    Intent intent = new Intent(BookDetailActivity.this, BookDetailActivity.class);
                    intent.putExtra("EXTRA_BOOK_ID", book.getId());
                    intent.putExtra("EXTRA_BOOK", book);
                    startActivity(intent);
                });
            }

            @Override
            public int getItemCount() {
                return listToDisplay != null ? listToDisplay.size() : 0;
            }
        };

        rvMoreBooks.setAdapter(adapter);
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
