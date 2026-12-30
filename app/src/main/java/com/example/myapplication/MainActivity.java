package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        // Bind Views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);

        // Handle Login click
        btnLogin.setOnClickListener(v -> performLogin());

        // Handle Sign Up click
        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(MainActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        loginWithCandidateUrl(email, password, 0);
    }

    private void loginWithCandidateUrl(String email, String password, int index) {
        if (index >= ApiConfig.BASE_URLS.length) {
            Toast.makeText(MainActivity.this, "Failed to connect to authentication server", Toast.LENGTH_LONG).show();
            return;
        }

        String targetUrl = ApiConfig.getLoginUrl(index);
        Log.d("MainActivity", "Attempting login at: " + targetUrl);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("password", password);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                targetUrl,
                jsonBody,
                response -> {
                    try {
                        boolean success = response.optBoolean("success", true);
                        if (success) {
                            String userEmail = response.optString("email", email);
                            String token = response.optString("token", "");

                            Toast.makeText(MainActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                            intent.putExtra("USER_EMAIL", userEmail);
                            intent.putExtra("USER_TOKEN", token);
                            startActivity(intent);
                            finish();
                        } else {
                            String message = response.optString("message", "Invalid email or password");
                            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Log.e("MainActivity", "Response Parsing Error: " + e.getMessage());
                        Toast.makeText(MainActivity.this, "Error parsing server response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String errorBody = new String(error.networkResponse.data);
                            JSONObject errorJson = new JSONObject(errorBody);
                            String message = errorJson.optString("message", "Invalid email or password");
                            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                            return;
                        } catch (Exception e) {
                            Log.e("MainActivity", "Error parsing error body: " + e.getMessage());
                        }
                    }
                    Log.w("MainActivity", "Login failed at " + targetUrl + ", trying next candidate...");
                    loginWithCandidateUrl(email, password, index + 1);
                }
        );

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(jsonObjectRequest);
    }
}
