package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
    private DatabaseHelper databaseHelper;

    private boolean isExpanded = false;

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

        // Receive Book object from Intent
        Book book = (Book) getIntent().getSerializableExtra("EXTRA_BOOK");

        if (book != null) {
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
            String title = book != null ? book.getTitle() : "Book";
            Toast.makeText(BookDetailActivity.this, "Reading " + title + "...", Toast.LENGTH_SHORT).show();
        });

        btnDownload.setOnClickListener(v -> {
            String title = book != null ? book.getTitle() : "Book";
            Toast.makeText(BookDetailActivity.this, "Downloading " + title + "...", Toast.LENGTH_SHORT).show();
        });

        // Setup "More Books" 2 Columns x 3 Rows Grid
        rvMoreBooks.setLayoutManager(new GridLayoutManager(this, 2));
        List<Book> moreBooks = databaseHelper.getAllBooks();
        if (moreBooks.size() > 6) {
            moreBooks = moreBooks.subList(0, 6);
        }
        BookAdapter moreBooksAdapter = new BookAdapter(moreBooks, selectedBook -> {
            Intent intent = new Intent(BookDetailActivity.this, BookDetailActivity.class);
            intent.putExtra("EXTRA_BOOK", selectedBook);
            startActivity(intent);
        });
        rvMoreBooks.setAdapter(moreBooksAdapter);
    }
}
