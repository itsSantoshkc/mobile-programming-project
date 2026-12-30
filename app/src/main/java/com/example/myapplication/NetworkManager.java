package com.example.myapplication;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class NetworkManager {

    public interface BookListCallback {
        void onSuccess(List<Book> books);
        void onError(String message);
    }

    public interface BookCallback {
        void onSuccess(Book book);
        void onError(String message);
    }

    public interface AuthCallback {
        void onSuccess(String email, String token);
        void onError(String message);
    }

    private static RequestQueue requestQueue;

    private static RequestQueue getQueue(Context context) {
        if (requestQueue == null) {
            requestQueue = Volley.newRequestQueue(context.getApplicationContext());
        }
        return requestQueue;
    }

    public static void fetchBooks(Context context, int candidateIndex, BookListCallback callback) {
        if (candidateIndex >= ApiConfig.BASE_URLS.length) {
            callback.onError("Could not connect to backend server");
            return;
        }

        String targetUrl = ApiConfig.getBooksUrl(candidateIndex);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                targetUrl,
                response -> {
                    try {
                        JSONArray array;
                        if (response.trim().startsWith("[")) {
                            array = new JSONArray(response);
                        } else {
                            JSONObject obj = new JSONObject(response);
                            array = obj.optJSONArray("data");
                            if (array == null) array = obj.optJSONArray("books");
                            if (array == null) array = new JSONArray();
                        }
                        List<Book> books = Book.listFromJsonArray(array);
                        callback.onSuccess(books);
                    } catch (Exception e) {
                        fetchBooks(context, candidateIndex + 1, callback);
                    }
                },
                error -> fetchBooks(context, candidateIndex + 1, callback)
        );

        getQueue(context).add(request);
    }

    public static void fetchBookDetail(Context context, String bookId, int candidateIndex, BookCallback callback) {
        if (candidateIndex >= ApiConfig.BASE_URLS.length) {
            callback.onError("Could not fetch book detail");
            return;
        }

        String targetUrl = ApiConfig.getBookDetailUrl(candidateIndex, bookId);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                targetUrl,
                response -> {
                    try {
                        JSONObject obj;
                        if (response.trim().startsWith("[")) {
                            JSONArray arr = new JSONArray(response);
                            obj = arr.length() > 0 ? arr.getJSONObject(0) : null;
                        } else {
                            JSONObject resObj = new JSONObject(response);
                            obj = resObj.optJSONObject("data");
                            if (obj == null) obj = resObj.optJSONObject("book");
                            if (obj == null) obj = resObj;
                        }

                        Book book = Book.fromJson(obj);
                        if (book != null) {
                            callback.onSuccess(book);
                        } else {
                            fetchBookDetail(context, bookId, candidateIndex + 1, callback);
                        }
                    } catch (Exception e) {
                        fetchBookDetail(context, bookId, candidateIndex + 1, callback);
                    }
                },
                error -> fetchBookDetail(context, bookId, candidateIndex + 1, callback)
        );

        getQueue(context).add(request);
    }

    public static void authenticate(Context context, String url, JSONObject jsonBody, AuthCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonBody,
                response -> {
                    boolean success = response.optBoolean("success", true);
                    if (success) {
                        String email = response.optString("email", jsonBody.optString("email"));
                        String token = response.optString("token", "");
                        callback.onSuccess(email, token);
                    } else {
                        String msg = response.optString("message", "Authentication failed");
                        callback.onError(msg);
                    }
                },
                error -> {
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String errBody = new String(error.networkResponse.data);
                            JSONObject errJson = new JSONObject(errBody);
                            callback.onError(errJson.optString("message", "Authentication failed"));
                            return;
                        } catch (Exception ignored) {}
                    }
                    callback.onError(null);
                }
        );

        getQueue(context).add(request);
    }
}
