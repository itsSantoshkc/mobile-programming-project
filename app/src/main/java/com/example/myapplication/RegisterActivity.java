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

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> performRegistration());

        tvLogin.setOnClickListener(v -> finish());
    }

    private void performRegistration() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        registerWithCandidateUrl(fullName, email, password, 0);
    }

    private void registerWithCandidateUrl(String fullName, String email, String password, int index) {
        if (index >= ApiConfig.BASE_URLS.length) {
            Toast.makeText(RegisterActivity.this, "Failed to connect to authentication server", Toast.LENGTH_LONG).show();
            return;
        }

        String targetUrl = ApiConfig.getRegisterUrl(index);
        Log.d("RegisterActivity", "Attempting registration at: " + targetUrl);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("full_name", fullName);
            jsonBody.put("email", email);
            jsonBody.put("password", password);
        } catch (JSONException e) {
            Log.e("RegisterActivity", "JSON Body Error: " + e.getMessage());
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

                            Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
                            intent.putExtra("USER_EMAIL", userEmail);
                            intent.putExtra("USER_TOKEN", token);
                            startActivity(intent);
                            finish();
                        } else {
                            String message = response.optString("message", "Registration failed");
                            Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Log.e("RegisterActivity", "Response Parsing Error: " + e.getMessage());
                        Toast.makeText(RegisterActivity.this, "Error parsing server response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String errorBody = new String(error.networkResponse.data);
                            JSONObject errorJson = new JSONObject(errorBody);
                            String message = errorJson.optString("message", "Registration failed");
                            Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();
                            return;
                        } catch (Exception e) {
                            Log.e("RegisterActivity", "Error parsing error body: " + e.getMessage());
                        }
                    }
                    Log.w("RegisterActivity", "Register failed at " + targetUrl + ", trying next candidate...");
                    registerWithCandidateUrl(fullName, email, password, index + 1);
                }
        );

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(jsonObjectRequest);
    }
}
