package com.ldt.musicr.ui.account;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ldt.musicr.R;
import com.ldt.musicr.db.MongoManager;
import com.ldt.musicr.ui.AppActivity;
import com.ldt.musicr.util.PreferenceUtil;

import org.bson.Document;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Check if user already has an auth token
        if (PreferenceUtil.getInstance().getAuthToken() != null) {
            startActivity(new Intent(this, AppActivity.class));
            finish();
            return;
        }

        final EditText emailField = findViewById(R.id.email);
        final EditText passwordField = findViewById(R.id.password);
        Button loginButton = findViewById(R.id.login_button);
        Button goToRegisterButton = findViewById(R.id.register_button);

        loginButton.setOnClickListener(v -> {
            String email = emailField.getText().toString();
            String password = passwordField.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            performLogin(email, password);
        });

        goToRegisterButton.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void performLogin(String email, String password) {
        MongoManager.login(email, password, new MongoManager.Callback<Document>() {
            @Override
            public void onComplete(Document user) {
                if (user != null) {
                    PreferenceUtil.getInstance().setUser(email, user.getObjectId("_id").toString());
                    Toast.makeText(LoginActivity.this, "Logged in!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, AppActivity.class));
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Login failed: Invalid credentials", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
