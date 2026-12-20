package com.example.connectapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText etUsername, etEmail, etPassword;
    private ProgressBar loginProgress;
    private Button btnLogin, btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Dark status bar icons on the light screen
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(true);

        // Keep content clear of the system bars and above the keyboard
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginRoot), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Connect to Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        loginProgress = findViewById(R.id.loginProgress);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // LOGIN: sign in an existing account
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            if (!isValid(email, password)) return;

            setLoading(true);
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        setLoading(false);
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show();
                            goToHome();
                        } else {
                            showError("Login failed", task.getException());
                        }
                    });
        });

        // REGISTER: create a new account (also signs the user in)
        btnRegister.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            if (TextUtils.isEmpty(username) || username.length() > 30) {
                etUsername.setError("Enter a username (1 to 30 characters)");
                return;
            }
            if (!isValid(email, password)) return;

            setLoading(true);
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        setLoading(false);
                        if (task.isSuccessful()) {
                            // Sign-up can return without a user, so fall back to the cached one
                            FirebaseUser user = task.getResult() != null ? task.getResult().getUser() : null;
                            if (user == null) user = mAuth.getCurrentUser();
                            if (user == null) {
                                Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();
                                goToHome();
                                return;
                            }
                            // Set displayName before the home screen loads
                            UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(username)
                                    .build();
                            user.updateProfile(profile).addOnCompleteListener(t -> {
                                Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();
                                goToHome();
                            });
                        } else {
                            showError("Registration failed", task.getException());
                        }
                    });
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Already signed in? Skip straight to the home screen.
        if (mAuth.getCurrentUser() != null) {
            goToHome();
        }
    }

    private boolean isValid(String email, String password) {
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return false;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return false;
        }
        return true;
    }

    private void setLoading(boolean loading) {
        loginProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        btnRegister.setEnabled(!loading);
    }

    private void showError(String title, Exception e) {
        String msg = (e != null && e.getMessage() != null) ? e.getMessage() : "Something went wrong";
        Toast.makeText(this, title + ": " + msg, Toast.LENGTH_LONG).show();
    }

    private void goToHome() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
}
