
package com.archi.happyhappenings;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends Activity {

    private EditText etLoginEmail, etLoginPassword;
    private Button btnLogin;
    private TextView tvRegister;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize views
        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        // Login button
        btnLogin.setOnClickListener(v -> loginUser());

        // Register navigation
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    MainActivity.class
            );
            startActivity(intent);
            finish();
        });
    }

    private void loginUser() {

        String email = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString();

        // Email validation
        if (email.isEmpty()) {
            etLoginEmail.setError("Please enter your email");
            etLoginEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etLoginEmail.setError("Please enter a valid email address");
            etLoginEmail.requestFocus();
            return;
        }

        // Password validation
        if (password.trim().isEmpty()) {
            etLoginPassword.setError("Please enter your password");
            etLoginPassword.requestFocus();
            return;
        }

        // Disable login button
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        // Firebase Login
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        if (mAuth.getCurrentUser() == null) {
                            resetLoginButton();

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Login failed. Please try again.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        String uid = mAuth.getCurrentUser().getUid();

                        // Get user profile from Firestore
                        db.collection("users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(document -> {

                                    resetLoginButton();

                                    if (!document.exists()) {

                                        Toast.makeText(
                                                LoginActivity.this,
                                                "User profile not found in database",
                                                Toast.LENGTH_LONG
                                        ).show();

                                        mAuth.signOut();
                                        return;
                                    }

                                    String role = document.getString("role");

                                    if (role == null || role.trim().isEmpty()) {

                                        Toast.makeText(
                                                LoginActivity.this,
                                                "User role not found",
                                                Toast.LENGTH_LONG
                                        ).show();

                                        mAuth.signOut();
                                        return;
                                    }

                                    role = role.trim().toLowerCase();

                                    // User Dashboard
                                    if (role.equals("user")) {

                                        Intent intent = new Intent(
                                                LoginActivity.this,
                                                UserDashboardActivity.class
                                        );

                                        intent.setFlags(
                                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        );

                                        startActivity(intent);
                                        finish();

                                    }
                                    // Vendor Dashboard
                                    else if (role.equals("vendor")) {

                                        Intent intent = new Intent(
                                                LoginActivity.this,
                                                VendorDashboardActivity.class
                                        );

                                        intent.setFlags(
                                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        );

                                        startActivity(intent);
                                        finish();

                                    }
                                    // Invalid Role
                                    else {

                                        Toast.makeText(
                                                LoginActivity.this,
                                                "Invalid user role: " + role,
                                                Toast.LENGTH_LONG
                                        ).show();

                                        mAuth.signOut();
                                    }
                                })
                                .addOnFailureListener(e -> {

                                    resetLoginButton();

                                    Toast.makeText(
                                            LoginActivity.this,
                                            "Failed to load user profile: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();

                                    mAuth.signOut();
                                });

                    } else {

                        resetLoginButton();

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed. Please try again.";

                        Toast.makeText(
                                LoginActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // Reset login button
    private void resetLoginButton() {
        btnLogin.setEnabled(true);
        btnLogin.setText("Login");
    }
}
