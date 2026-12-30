package com.example.myapplication;

public class ApiConfig {
    public static final String BASE_URL = "http://127.0.0.1:5000";

    public static String getLoginUrl() {
        return BASE_URL + "/api/auth/login";
    }

    public static String getRegisterUrl() {
        return BASE_URL + "/api/auth/register";
    }

    public static String getBooksUrl() {
        return BASE_URL + "/api/books";
    }

    public static String getBookDetailUrl(String bookId) {
        return BASE_URL + "/api/books/" + bookId;
    }
}
