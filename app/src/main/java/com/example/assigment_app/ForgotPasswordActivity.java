package com.example.assigment_app;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// This Activity shows the CalmU Forgot password screen.
// It only asks for an email address, checks that it looks valid, and then
// pretends to send a password reset link.
// NOTE: This is only a prototype. There is no real database or Firebase yet,
// so no email is actually sent.
public class ForgotPasswordActivity extends AppCompatActivity {

    // This is the email input box from activity_forgot_password.xml.
    private TextInputLayout layoutEmail;
    private TextInputEditText inputEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Connect the Java variables to the views in the XML layout.
        layoutEmail = findViewById(R.id.layout_email);
        inputEmail = findViewById(R.id.input_email);

        // When the user taps "Reset password", check the email field.
        findViewById(R.id.button_reset_password).setOnClickListener(v -> attemptResetPassword());

        // When the user taps "Back to login", just close this screen.
        // Since LoginActivity opened this screen, closing it with finish()
        // takes the user back to the Login screen underneath.
        findViewById(R.id.text_back_to_login).setOnClickListener(v -> finish());
    }

    // This method checks that the email field is filled in and looks like a
    // real email address before "sending" the reset link.
    private void attemptResetPassword() {
        String email = inputEmail.getText() != null ? inputEmail.getText().toString().trim() : "";

        // Clear any old error message before checking again.
        layoutEmail.setError(null);

        boolean isValid = true;

        if (TextUtils.isEmpty(email)) {
            layoutEmail.setError(getString(R.string.login_error_email_required));
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError(getString(R.string.login_error_email_invalid));
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        // Pretend the reset link was sent.
        // (There is no real backend yet, so no email is actually sent.)
        Toast.makeText(this, R.string.forgot_password_success_message, Toast.LENGTH_SHORT).show();

        // Go back to the Login screen.
        finish();
    }
}
