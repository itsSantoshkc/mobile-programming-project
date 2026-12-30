package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword, etConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvLogin = findViewById(R.id.tvLogin);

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
            Toast.makeText(this, "Failed to connect to authentication server", Toast.LENGTH_LONG).show();
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("full_name", fullName);
            body.put("email", email);
            body.put("password", password);
        } catch (JSONException ignored) {}

        String url = ApiConfig.getRegisterUrl(index);

        NetworkManager.authenticate(this, url, body, new NetworkManager.AuthCallback() {
            @Override
            public void onSuccess(String emailRes, String token) {
                Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
                intent.putExtra("USER_EMAIL", emailRes);
                intent.putExtra("USER_TOKEN", token);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String message) {
                if (message != null) {
                    Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();
                } else {
                    registerWithCandidateUrl(fullName, email, password, index + 1);
                }
            }
        });
    }
}
