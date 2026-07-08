package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputEditText inputEmail;
    private TextInputEditText inputPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            openChat();
            return;
        }

        setContentView(R.layout.activity_login);

        databaseHelper = new DatabaseHelper(this);
        layoutEmail = findViewById(R.id.layout_email);
        layoutPassword = findViewById(R.id.layout_password);
        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);

        findViewById(R.id.button_login).setOnClickListener(v -> attemptLogin());

        findViewById(R.id.text_create_account).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.text_forgot_password).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void attemptLogin() {
        String email = inputEmail.getText() != null ? inputEmail.getText().toString().trim() : "";
        String password = inputPassword.getText() != null ? inputPassword.getText().toString() : "";

        layoutEmail.setError(null);
        layoutPassword.setError(null);

        boolean isValid = true;

        if (TextUtils.isEmpty(email)) {
            layoutEmail.setError(getString(R.string.login_error_email_required));
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError(getString(R.string.login_error_email_invalid));
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            layoutPassword.setError(getString(R.string.login_error_password_required));
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        if (!databaseHelper.isValidLogin(email, password)) {
            layoutPassword.setError(getString(R.string.login_error_invalid_credentials));
            return;
        }

        Toast.makeText(this, R.string.login_success_message, Toast.LENGTH_SHORT).show();
        sessionManager.saveLogin(email);
        openChat();
    }

    private void openChat() {
        Intent intent = new Intent(LoginActivity.this, ChatActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
