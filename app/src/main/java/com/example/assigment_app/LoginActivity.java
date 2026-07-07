package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// This Activity shows the CalmU Login screen.
// It lets the user type an email and password, checks that the input
// looks valid, and then either shows a success message or moves to the
// Sign up / Forgot password screens.
// NOTE: This is only a prototype. There is no real database or Firebase yet,
// so "logging in" does not check a real account, it just validates the form.
public class LoginActivity extends AppCompatActivity {

    // These are the input boxes from activity_login.xml.
    // We use TextInputLayout so we can show error messages under the fields.
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputEditText inputEmail;
    private TextInputEditText inputPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Connect the Java variables to the views in the XML layout.
        layoutEmail = findViewById(R.id.layout_email);
        layoutPassword = findViewById(R.id.layout_password);
        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);

        // When the user taps "Login", check the form.
        findViewById(R.id.button_login).setOnClickListener(v -> attemptLogin());

        // When the user taps "Create account", open the Sign up screen.
        // We use an Intent because that is how Android moves from one
        // Activity (screen) to another.
        findViewById(R.id.text_create_account).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

        // When the user taps "Forgot password?", open the Forgot password screen.
        findViewById(R.id.text_forgot_password).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    // This method checks that the email and password look correct before
    // "logging in". Validation matters because we don't want to accept
    // empty or badly formatted input, even in a prototype without a backend.
    private void attemptLogin() {
        String email = inputEmail.getText() != null ? inputEmail.getText().toString().trim() : "";
        String password = inputPassword.getText() != null ? inputPassword.getText().toString() : "";

        // Clear any old error messages before checking again.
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

        // If any field failed validation, stop here and let the user fix it.
        if (!isValid) {
            return;
        }

        // Everything looks good, so just show a success message.
        // (There is no real account check yet since there is no database.)
        Toast.makeText(this, R.string.login_success_message, Toast.LENGTH_SHORT).show();
    }
}
