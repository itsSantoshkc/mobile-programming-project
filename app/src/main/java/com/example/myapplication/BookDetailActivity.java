package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookDetailActivity extends AppCompatActivity {

    private ImageView ivHeaderBackground, ivCoverPage;
    private TextView tvDetailTitle, tvDetailAuthor, tvBookDescription, tvReadMore;
    private RecyclerView rvMoreBooks;

    private boolean isExpanded = false;
    private String currentBookId;

    private final List<Book> moreBooksList = new ArrayList<>();
    private BookGridAdapter moreBooksAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        ImageButton btnBack = findViewById(R.id.btnBack);
        ivHeaderBackground = findViewById(R.id.ivHeaderBackground);
        ivCoverPage = findViewById(R.id.ivCoverPage);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailAuthor = findViewById(R.id.tvDetailAuthor);
        tvBookDescription = findViewById(R.id.tvBookDescription);
        tvReadMore = findViewById(R.id.tvReadMore);
        Button btnReadNow = findViewById(R.id.btnReadNow);
        ImageButton btnDownload = findViewById(R.id.btnDownload);
        rvMoreBooks = findViewById(R.id.rvMoreBooks);

        btnBack.setOnClickListener(v -> finish());

        Book passedBook = (Book) getIntent().getSerializableExtra("EXTRA_BOOK");
        String passedId = getIntent().getStringExtra("EXTRA_BOOK_ID");

        if (passedBook != null) {
            currentBookId = passedBook.getId();
            displayBookDetails(passedBook);
        } else if (passedId != null) {
            currentBookId = passedId;
        }

        if (currentBookId != null && !currentBookId.isEmpty()) {
            loadBookDetailFromBackend(currentBookId);
        }

        tvReadMore.setOnClickListener(v -> toggleReadMore());

        btnReadNow.setOnClickListener(v -> Toast.makeText(this, "Reading " + tvDetailTitle.getText() + "...", Toast.LENGTH_SHORT).show());
        btnDownload.setOnClickListener(v -> Toast.makeText(this, "Downloading " + tvDetailTitle.getText() + "...", Toast.LENGTH_SHORT).show());

        setupMoreBooksGrid();
        loadMoreBooksFromBackend();
    }

    private void toggleReadMore() {
        if (isExpanded) {
            tvBookDescription.setMaxLines(4);
            tvReadMore.setText("Read More");
            isExpanded = false;
        } else {
            tvBookDescription.setMaxLines(Integer.MAX_VALUE);
            tvReadMore.setText("Read Less");
            isExpanded = true;
        }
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

    private void loadBookDetailFromBackend(String bookId) {
        NetworkManager.fetchBookDetail(this, bookId, 0, new NetworkManager.BookCallback() {
            @Override
            public void onSuccess(Book book) {
                displayBookDetails(book);
            }

            @Override
            public void onError(String message) {}
        });
    }

    private void setupMoreBooksGrid() {
        rvMoreBooks.setLayoutManager(new GridLayoutManager(this, 2));
        moreBooksAdapter = new BookGridAdapter(moreBooksList);
        rvMoreBooks.setAdapter(moreBooksAdapter);
    }

    private void loadMoreBooksFromBackend() {
        NetworkManager.fetchBooks(this, 0, new NetworkManager.BookListCallback() {
            @Override
            public void onSuccess(List<Book> books) {
                moreBooksList.clear();
                for (Book b : books) {
                    if (currentBookId != null && currentBookId.equals(b.getId())) continue;
                    moreBooksList.add(b);
                    if (moreBooksList.size() >= 6) break;
                }
                moreBooksAdapter.updateBooks(moreBooksList);
            }

            @Override
            public void onError(String message) {}
        });
    }
}
