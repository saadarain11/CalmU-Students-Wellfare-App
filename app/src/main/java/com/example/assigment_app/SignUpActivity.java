package com.example.assigment_app;

import android.os.Bundle;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SignUpActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private TextInputLayout layoutName;
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputLayout layoutConfirmPassword;
    private TextInputEditText inputName;
    private TextInputEditText inputEmail;
    private TextInputEditText inputPassword;
    private TextInputEditText inputConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        layoutName = findViewById(R.id.layout_name);
        layoutEmail = findViewById(R.id.layout_email);
        layoutPassword = findViewById(R.id.layout_password);
        layoutConfirmPassword = findViewById(R.id.layout_confirm_password);
        inputName = findViewById(R.id.input_name);
        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);
        inputConfirmPassword = findViewById(R.id.input_confirm_password);

        findViewById(R.id.button_signup).setOnClickListener(v -> attemptSignUp());
        findViewById(R.id.text_login_link).setOnClickListener(v -> finish());
    }

    private void attemptSignUp() {
        String name = inputName.getText() != null ? inputName.getText().toString().trim() : "";
        String email = inputEmail.getText() != null ? inputEmail.getText().toString().trim() : "";
        String password = inputPassword.getText() != null ? inputPassword.getText().toString() : "";
        String confirmPassword = inputConfirmPassword.getText() != null
                ? inputConfirmPassword.getText().toString() : "";

        // Clear any old error messages before checking again.
        layoutName.setError(null);
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutConfirmPassword.setError(null);

        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            layoutName.setError(getString(R.string.signup_error_name_required));
            isValid = false;
        }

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
        } else if (password.length() < 6) {
            layoutPassword.setError(getString(R.string.signup_error_password_short));
            isValid = false;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            layoutConfirmPassword.setError(getString(R.string.signup_error_confirm_password_required));
            isValid = false;
        } else if (!TextUtils.isEmpty(password) && !password.equals(confirmPassword)) {
            layoutConfirmPassword.setError(getString(R.string.signup_error_password_mismatch));
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        if (databaseHelper.emailExists(email)) {
            layoutEmail.setError(getString(R.string.signup_error_email_exists));
            return;
        }

        if (!databaseHelper.createUser(name, email, password)) {
            Toast.makeText(this, R.string.signup_error_create_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, R.string.signup_success_message, Toast.LENGTH_SHORT).show();
        sessionManager.saveLogin(email);

        Intent intent = new Intent(SignUpActivity.this, ChatActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
