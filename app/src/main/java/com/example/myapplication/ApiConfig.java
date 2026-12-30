package com.example.myapplication;

public class ApiConfig {
    public static final String[] BASE_URLS = new String[]{
        "http://127.0.0.1:5000/api/books",
        "http://localhost:5000/api/books",
        "http://192.168.1.64:5000/api/books",
        "http://192.168.1.177:5000/api/books",
        "http://10.0.2.2:5000/api/books"
    };

    public static String getWorkingBaseUrl() {
        return BASE_URLS[0];
    }
}
