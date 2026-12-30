package com.example.myapplication;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Book implements Serializable {
    private final String id;
    private final String title;
    private final String author;
    private final String date;
    private final String description;
    private final String imageName;

    public Book(String id, String title, String author, String date, String description, String imageName) {
        this.id = id != null ? id : "";
        this.title = title != null ? title : "Untitled";
        this.author = author != null ? author : "Unknown Author";

        if (date != null && date.contains("T")) {
            this.date = date.split("T")[0];
        } else {
            this.date = date != null ? date : "N/A";
        }

        this.description = description != null ? description : "";
        this.imageName = imageName != null ? imageName : "";
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getDate() { return date; }
    public String getDescription() { return description; }
    public String getImageName() { return imageName; }

    public static Book fromJson(JSONObject obj) {
        if (obj == null) return null;
        String id = obj.optString("_id", obj.optString("id", ""));
        String title = obj.optString("title", "Untitled");
        String author = obj.optString("author", "Unknown Author");
        String date = obj.optString("published_date", obj.optString("date", obj.optString("publishedDate", "N/A")));
        String description = obj.optString("desc", obj.optString("description", ""));
        String imageName = obj.optString("image_url", obj.optString("imageName", obj.optString("cover", obj.optString("image", ""))));

        return new Book(id, title, author, date, description, imageName);
    }

    public static List<Book> listFromJsonArray(JSONArray array) {
        List<Book> books = new ArrayList<>();
        if (array == null) return books;
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (obj != null) {
                Book book = fromJson(obj);
                if (book != null) {
                    books.add(book);
                }
            }
        }
        return books;
    }
}
