package com.example.assigment_app;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// This Activity shows the CalmU Sign up screen.
// It lets a new user type their full name, email, password and confirm
// password, checks that everything looks correct, and then "creates" the
// account by just showing a success message.
// NOTE: This is only a prototype. There is no real database or Firebase yet,
// so no account is actually saved anywhere.
public class SignUpActivity extends AppCompatActivity {

    // These are the input boxes from activity_signup.xml.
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

        // Connect the Java variables to the views in the XML layout.
        layoutName = findViewById(R.id.layout_name);
        layoutEmail = findViewById(R.id.layout_email);
        layoutPassword = findViewById(R.id.layout_password);
        layoutConfirmPassword = findViewById(R.id.layout_confirm_password);
        inputName = findViewById(R.id.input_name);
        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);
        inputConfirmPassword = findViewById(R.id.input_confirm_password);

        // When the user taps "Create account", check the form.
        findViewById(R.id.button_signup).setOnClickListener(v -> attemptSignUp());

        // When the user taps "Login" (already have an account), just close
        // this screen. Since LoginActivity opened this screen, closing it
        // with finish() takes the user back to the Login screen that is
        // already waiting underneath.
        findViewById(R.id.text_login_link).setOnClickListener(v -> finish());
    }

    // This method checks that all the sign up fields look correct.
    // Validation matters here even more than on Login, because we are
    // collecting brand new account details and want to catch mistakes
    // (like mismatched passwords) before "creating" the account.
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
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            layoutConfirmPassword.setError(getString(R.string.signup_error_confirm_password_required));
            isValid = false;
        } else if (!TextUtils.isEmpty(password) && !password.equals(confirmPassword)) {
            layoutConfirmPassword.setError(getString(R.string.signup_error_password_mismatch));
            isValid = false;
        }

        // If any field failed validation, stop here and let the user fix it.
        if (!isValid) {
            return;
        }

        // Everything looks good, so pretend the account was created.
        // (There is no real database yet, so nothing is actually saved.)
        Toast.makeText(this, R.string.signup_success_message, Toast.LENGTH_SHORT).show();

        // Go back to the Login screen so the user can sign in with the
        // account they just "created".
        finish();
    }
}
