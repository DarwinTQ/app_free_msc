package com.freemsc.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.freemsc.app.R;
import com.freemsc.app.data.model.UserProfile;
import com.freemsc.app.data.repository.AuthRepository;
import com.freemsc.app.ui.main.MainActivity;
import com.freemsc.app.util.Resource;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout;
    private TextInputEditText emailInput;
    private TextInputLayout passwordLayout;
    private TextInputEditText passwordInput;
    private Button loginButton;
    private TextView registerLink;
    private ProgressBar progressBar;

    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authRepository = new AuthRepository(this);

        emailLayout = findViewById(R.id.login_email_layout);
        emailInput = findViewById(R.id.login_email_input);
        passwordLayout = findViewById(R.id.login_password_layout);
        passwordInput = findViewById(R.id.login_password_input);
        loginButton = findViewById(R.id.login_button);
        registerLink = findViewById(R.id.login_register_link);
        progressBar = findViewById(R.id.login_progress);

        setupTextWatchers();
        setupClickListeners();
        setupDemoHint();
    }

    private void setupTextWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                emailLayout.setError(null);
                passwordLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        emailInput.addTextChangedListener(watcher);
        passwordInput.addTextChangedListener(watcher);
    }

    private void setupDemoHint() {
        emailInput.setText("demo@freemsc.app");
        passwordInput.setText("demo123");
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(v -> attemptLogin());
        registerLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private boolean validateInputs() {
        String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

        boolean valid = true;

        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.field_required));
            valid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.invalid_email));
            valid = false;
        }

        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.field_required));
            valid = false;
        } else if (password.length() < 6) {
            passwordLayout.setError(getString(R.string.invalid_password));
            valid = false;
        }

        return valid;
    }

    private void attemptLogin() {
        if (!validateInputs()) return;

        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        setLoading(true);

        new Thread(() -> {
            Resource<UserProfile> result = authRepository.login(email, password);

            runOnUiThread(() -> {
                setLoading(false);

                if (result.isSuccess()) {
                    navigateToMain();
                } else {
                    String msg = result.message != null ? result.message : getString(R.string.error_generic);
                    Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        loginButton.setText(loading ? "" : getString(R.string.login_button));
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        emailInput.setEnabled(!loading);
        passwordInput.setEnabled(!loading);
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
