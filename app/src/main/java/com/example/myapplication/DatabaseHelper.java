package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "UserDB.db";
    private static final int DATABASE_VERSION = 3;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_FULL_NAME = "full_name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";

    // Books table
    private static final String TABLE_BOOKS = "books";
    private static final String COLUMN_BOOK_ID = "id";
    private static final String COLUMN_BOOK_TITLE = "title";
    private static final String COLUMN_BOOK_AUTHOR = "author";
    private static final String COLUMN_BOOK_DATE = "date";
    private static final String COLUMN_BOOK_DESCRIPTION = "description";
    private static final String COLUMN_BOOK_IMAGE_NAME = "image_name";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_FULL_NAME + " TEXT, "
                + COLUMN_EMAIL + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT" + ")";

        String CREATE_BOOKS_TABLE = "CREATE TABLE " + TABLE_BOOKS + " ("
                + COLUMN_BOOK_ID + " TEXT PRIMARY KEY, "
                + COLUMN_BOOK_TITLE + " TEXT, "
                + COLUMN_BOOK_AUTHOR + " TEXT, "
                + COLUMN_BOOK_DATE + " TEXT, "
                + COLUMN_BOOK_DESCRIPTION + " TEXT, "
                + COLUMN_BOOK_IMAGE_NAME + " TEXT" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_BOOKS_TABLE);

        seedDefaultBooks(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    private void seedDefaultBooks(SQLiteDatabase db) {
        List<Book> books = new ArrayList<>();
        books.add(new Book("1", "The Great Gatsby", "F. Scott Fitzgerald", "1925-04-10",
                "Set in the Jazz Age on Long Island, near New York City, the novel depicts first-person narrator Nick Carraway's interactions with mysterious millionaire Jay Gatsby and Gatsby's obsession to reunite with his former lover, Daisy Buchanan.",
                "the_great_gatsby_cover"));

        books.add(new Book("2", "To Kill a Mockingbird", "Harper Lee", "1960-07-11",
                "The unforgettable novel of a childhood in a sleepy Southern town and the crisis of conscience that rocked it, To Kill A Mockingbird became an instant bestseller and a critical success.",
                "to_kill_a_mockingbirdcover"));

        books.add(new Book("3", "1984", "George Orwell", "1949-06-08",
                "Winston Smith rewrites history for the Ministry of Truth, but secretly rebels against the totalitarian Big Brother in a dystopian future governed by endless war and propaganda.",
                "cover_1984"));

        books.add(new Book("4", "Pride and Prejudice", "Jane Austen", "1813-01-28",
                "A classic romantic novel following Elizabeth Bennet as she deals with issues of manners, upbringing, morality, education, and marriage in the landed gentry of 19th-century England.",
                "pride_and_prejudice_cover"));

        books.add(new Book("5", "The Catcher in the Rye", "J.D. Salinger", "1951-07-16",
                "The story of Holden Caulfield, a teenage boy who leaves his prep school in Pennsylvania and wanders around New York City, expressing his disillusionment with adult society.",
                "catcher_in_the_rye_cover"));

        books.add(new Book("6", "The Hobbit", "J.R.R. Tolkien", "1937-09-21",
                "Bilbo Baggins is a quiet hobbit who is swept into an epic quest to reclaim the lost Dwarf Kingdom of Erebor from the fearsome dragon Smaug.",
                "the_hobbit_cover"));

        books.add(new Book("7", "Fahrenheit 451", "Ray Bradbury", "1953-10-19",
                "Guy Montag is a fireman living in a dystopian American society where books are outlawed and firemen burn any that are found.",
                "fahrenheit451_cover"));

        books.add(new Book("8", "Moby-Dick", "Herman Melville", "1851-10-18",
                "The narrative of Captain Ahab's obsessive quest to seek revenge on Moby Dick, the giant white whale that severed Ahab's leg at the knee on his previous voyage.",
                "mobby_dick_cover"));

        books.add(new Book("9", "Brave New World", "Aldous Huxley", "1932-08-30",
                "A dystopian novel exploring a futuristic World State, inhabited by genetically modified citizens and an intelligence-based social hierarchy.",
                "brand_new_world_cover"));

        books.add(new Book("10", "The Alchemist", "Paulo Coelho", "1988-04-15",
                "Following a young Andalusian shepherd named Santiago in his journey to Egypt, after having a recurring dream of finding a treasure there.",
                "the_alchemist_cover"));

        for (Book b : books) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_BOOK_ID, b.getId());
            values.put(COLUMN_BOOK_TITLE, b.getTitle());
            values.put(COLUMN_BOOK_AUTHOR, b.getAuthor());
            values.put(COLUMN_BOOK_DATE, b.getDate());
            values.put(COLUMN_BOOK_DESCRIPTION, b.getDescription());
            values.put(COLUMN_BOOK_IMAGE_NAME, b.getImageName());
            db.insertWithOnConflict(TABLE_BOOKS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    public void ensureBooksPopulated() {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_BOOKS, null);
        if (cursor != null) {
            if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                seedDefaultBooks(db);
            }
            cursor.close();
        }
    }

    public void saveBooks(List<Book> books) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Book b : books) {
                ContentValues values = new ContentValues();
                values.put(COLUMN_BOOK_ID, b.getId());
                values.put(COLUMN_BOOK_TITLE, b.getTitle());
                values.put(COLUMN_BOOK_AUTHOR, b.getAuthor());
                values.put(COLUMN_BOOK_DATE, b.getDate());
                values.put(COLUMN_BOOK_DESCRIPTION, b.getDescription());
                values.put(COLUMN_BOOK_IMAGE_NAME, b.getImageName());
                db.insertWithOnConflict(TABLE_BOOKS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public boolean insertUser(String fullName, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FULL_NAME, fullName);
        values.put(COLUMN_EMAIL, email.toLowerCase().trim());
        values.put(COLUMN_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUserEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email.toLowerCase().trim()});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean checkUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email.toLowerCase().trim(), password});
        boolean isValid = cursor.getCount() > 0;
        cursor.close();
        return isValid;
    }

    public List<Book> getAllBooks() {
        List<Book> bookList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT * FROM " + TABLE_BOOKS;
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_TITLE));
                String author = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_AUTHOR));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_DATE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_DESCRIPTION));
                String imageName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_IMAGE_NAME));

                bookList.add(new Book(id, title, author, date, description, imageName));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bookList;
    }

    public List<Book> searchBooks(String query) {
        List<Book> bookList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String searchQuery = "SELECT * FROM " + TABLE_BOOKS + " WHERE " + COLUMN_BOOK_TITLE + " LIKE ? OR " + COLUMN_BOOK_AUTHOR + " LIKE ?";
        String searchParam = "%" + query.trim().toLowerCase() + "%";
        Cursor cursor = db.rawQuery(searchQuery, new String[]{searchParam, searchParam});

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_TITLE));
                String author = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_AUTHOR));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_DATE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_DESCRIPTION));
                String imageName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_IMAGE_NAME));

                bookList.add(new Book(id, title, author, date, description, imageName));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bookList;
    }
}
