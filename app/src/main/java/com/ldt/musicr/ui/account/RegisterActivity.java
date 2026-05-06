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

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        final EditText emailField = findViewById(R.id.email);
        final EditText passwordField = findViewById(R.id.password);
        Button registerButton = findViewById(R.id.register_button);
        Button backToLoginButton = findViewById(R.id.back_to_login);

        registerButton.setOnClickListener(v -> {
            String email = emailField.getText().toString();
            String password = passwordField.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            performRegister(email, password);
        });

        backToLoginButton.setOnClickListener(v -> finish());
    }

    private void performRegister(String email, String password) {
        MongoManager.register(email, password, new MongoManager.Callback<Boolean>() {
            @Override
            public void onComplete(Boolean success) {
                if (success) {
                    Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                    // Auto-login after registration
                    performLoginAfterRegister(email, password);
                } else {
                    Toast.makeText(RegisterActivity.this, "User already exists or registration failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(RegisterActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void performLoginAfterRegister(String email, String password) {
        MongoManager.login(email, password, new MongoManager.Callback<Document>() {
            @Override
            public void onComplete(Document user) {
                if (user != null) {
                    PreferenceUtil.getInstance().setUser(email, user.getObjectId("_id").toString());
                    Intent intent = new Intent(RegisterActivity.this, AppActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Login failed after registration", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(RegisterActivity.this, "Error during auto-login: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
