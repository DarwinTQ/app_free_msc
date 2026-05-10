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
import com.freemsc.app.data.repository.UserRepository;
import com.freemsc.app.ui.main.MainActivity;
import com.freemsc.app.util.Resource;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout nameLayout;
    private TextInputEditText nameInput;
    private TextInputLayout emailLayout;
    private TextInputEditText emailInput;
    private TextInputLayout passwordLayout;
    private TextInputEditText passwordInput;
    private Button registerButton;
    private TextView loginLink;
    private ProgressBar progressBar;

    private AuthRepository authRepository;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authRepository = new AuthRepository(this);
        userRepository = new UserRepository(this);

        nameLayout = findViewById(R.id.register_name_layout);
        nameInput = findViewById(R.id.register_name_input);
        emailLayout = findViewById(R.id.register_email_layout);
        emailInput = findViewById(R.id.register_email_input);
        passwordLayout = findViewById(R.id.register_password_layout);
        passwordInput = findViewById(R.id.register_password_input);
        registerButton = findViewById(R.id.register_button);
        loginLink = findViewById(R.id.register_login_link);
        progressBar = findViewById(R.id.register_progress);

        setupTextWatchers();
        setupClickListeners();
    }

    private void setupTextWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                nameLayout.setError(null);
                emailLayout.setError(null);
                passwordLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        nameInput.addTextChangedListener(watcher);
        emailInput.addTextChangedListener(watcher);
        passwordInput.addTextChangedListener(watcher);
    }

    private void setupClickListeners() {
        registerButton.setOnClickListener(v -> attemptRegister());
        loginLink.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private boolean validateInputs() {
        String name = nameInput.getText() != null ? nameInput.getText().toString().trim() : "";
        String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

        boolean valid = true;

        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.field_required));
            valid = false;
        }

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

    private void attemptRegister() {
        if (!validateInputs()) return;

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        setLoading(true);

        new Thread(() -> {
            Resource<UserProfile> result = authRepository.register(email, password, name);

            runOnUiThread(() -> {
                setLoading(false);

                if (result.isSuccess() && result.data != null) {
                    UserProfile profile = result.data;

                    userRepository.createProfile(profile, new UserRepository.RepositoryCallback<UserProfile>() {
                        @Override
                        public void onSuccess(UserProfile result) {
                            navigateToMain();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            navigateToMain();
                        }
                    });
                } else {
                    String msg = result.message != null ? result.message : getString(R.string.error_generic);
                    Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private void setLoading(boolean loading) {
        registerButton.setEnabled(!loading);
        registerButton.setText(loading ? "" : getString(R.string.register_button));
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        nameInput.setEnabled(!loading);
        emailInput.setEnabled(!loading);
        passwordInput.setEnabled(!loading);
    }

    private void navigateToMain() {
        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
