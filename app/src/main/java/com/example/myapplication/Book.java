package com.example.myapplication;

import java.io.Serializable;

public class Book implements Serializable {
    private String id;
    private String title;
    private String author;
    private String date;
    private String description;
    private String imageName;

    public Book(String id, String title, String author, String date, String description, String imageName) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.date = date;
        this.description = description;
        this.imageName = imageName;
    }

    public Book(String title, String author, String date, String description, String imageName) {
        this("", title, author, date, description, imageName);
    }

    public Book(String title, String author, String date, String imageName) {
        this("", title, author, date, "Set in the Jazz Age on Long Island, near New York City, the novel depicts first-person narrator Nick Carraway's interactions with mysterious millionaire Jay Gatsby and Gatsby's obsession to reunite with his former lover, Daisy Buchanan. A youthfully handsome man who threw lavish parties at his estate in West Egg, Gatsby's mysterious past intrigues everyone. The story primary concerns the young and mysterious millionaire Jay Gatsby and his quixotic passion and obsession with the beautiful Daisy Buchanan. Considered to be Fitzgerald's magnum opus, The Great Gatsby explores themes of decadence, idealism, resistance to change, social upheaval, and excess, creating a portrait of the Roaring Twenties that has been described as a cautionary tale regarding the American Dream.", imageName);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }
}
