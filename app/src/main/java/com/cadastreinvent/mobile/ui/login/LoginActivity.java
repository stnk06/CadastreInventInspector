package com.cadastreinvent.mobile.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.cadastreinvent.mobile.R;
import com.cadastreinvent.mobile.domain.Result;
import com.cadastreinvent.mobile.ui.tasks.MainActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private LoginViewModel loginViewModel;
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private TextInputLayout emailInputLayout;
    private TextInputLayout passwordInputLayout;
    private MaterialButton loginButton;
    private ProgressBar loadingProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        loginViewModel = new ViewModelProvider(this, new LoginViewModelFactory(this))
                .get(LoginViewModel.class);

        if (loginViewModel.checkAutoLogin()) {
            navigateToMainActivity();
            return;
        }

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        emailInputLayout = findViewById(R.id.emailInputLayout);
        passwordInputLayout = findViewById(R.id.passwordInputLayout);
        loginButton = findViewById(R.id.loginButton);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);

        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText() != null ? emailEditText.getText().toString() : "";
            String password = passwordEditText.getText() != null ? passwordEditText.getText().toString() : "";

            emailInputLayout.setError(null);
            passwordInputLayout.setError(null);

            loginViewModel.login(email, password);
        });

        loginViewModel.getLoginState().observe(this, result -> {
            if (result instanceof Result.Loading) {
                loadingProgressBar.setVisibility(View.VISIBLE);
                loginButton.setEnabled(false);
            } else if (result instanceof Result.Success) {
                loadingProgressBar.setVisibility(View.GONE);
                loginButton.setEnabled(true);
                navigateToMainActivity();
            } else if (result instanceof Result.Error) {
                loadingProgressBar.setVisibility(View.GONE);
                loginButton.setEnabled(true);
                Result.Error<Boolean> errorResult = (Result.Error<Boolean>) result;
                showLoginFailed(errorResult.exception.getMessage());
            }
        });
    }

    private void navigateToMainActivity() {
        Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);

        finish();
    }

    private void showLoginFailed(String errorString) {
        Toast.makeText(getApplicationContext(), errorString, Toast.LENGTH_LONG).show();
    }
}