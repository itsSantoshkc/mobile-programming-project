package com.example.myapplication;

public class ApiConfig {
    public static final String[] BASE_URLS = new String[]{
        "http://127.0.0.1:5000",
        "http://localhost:5000",
        "http://192.168.1.64:5000",
        "http://192.168.1.177:5000",
        "http://10.0.2.2:5000"
    };

    public static String getLoginUrl(int index) {
        return BASE_URLS[index] + "/api/auth/login";
    }

    public static String getRegisterUrl(int index) {
        return BASE_URLS[index] + "/api/auth/register";
    }

    public static String getBooksUrl(int index) {
        return BASE_URLS[index] + "/api/books";
    }

    public static String getBookDetailUrl(int index, String bookId) {
        return BASE_URLS[index] + "/api/books/" + bookId;
    }
}
