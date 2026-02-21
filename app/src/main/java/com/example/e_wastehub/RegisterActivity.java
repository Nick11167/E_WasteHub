package com.example.e_wastehub;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.e_wastehub.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etPhone, etEmail, etPassword;
    private RadioButton rbUser, rbCollector;
    private CardView cardUser, cardCollector;
    private MaterialButton btnRegister;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rbUser = findViewById(R.id.rbUser);
        rbCollector = findViewById(R.id.rbCollector);
        cardUser = findViewById(R.id.cardUser);
        cardCollector = findViewById(R.id.cardCollector);
        btnRegister = findViewById(R.id.btnRegister);

        // Default select User
        rbUser.setChecked(true);
        rbCollector.setChecked(false);

        // Fix radio selection — clicking card selects that role
        cardUser.setOnClickListener(v -> {
            rbUser.setChecked(true);
            rbCollector.setChecked(false);
        });

        cardCollector.setOnClickListener(v -> {
            rbCollector.setChecked(true);
            rbUser.setChecked(false);
        });

        rbUser.setOnClickListener(v -> {
            rbUser.setChecked(true);
            rbCollector.setChecked(false);
        });

        rbCollector.setOnClickListener(v -> {
            rbCollector.setChecked(true);
            rbUser.setChecked(false);
        });

        btnRegister.setOnClickListener(v -> registerUser());

        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String role = rbCollector.isChecked() ? "collector" : "user";

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name required");
            etName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone required");
            etPhone.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email required");
            etEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("Creating account...");

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    User user = new User(uid, name, email, phone, role);

                    db.collection("users").document(uid).set(user)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this,
                                        "Account created! Welcome 🌱",
                                        Toast.LENGTH_SHORT).show();
                                Intent intent;
                                if ("collector".equals(role)) {
                                    intent = new Intent(this,
                                            CollectorDashboardActivity.class);
                                } else {
                                    intent = new Intent(this,
                                            UserDashboardActivity.class);
                                }
                                startActivity(intent);
                                finishAffinity();
                            })
                            .addOnFailureListener(e -> {
                                btnRegister.setEnabled(true);
                                btnRegister.setText("CREATE ACCOUNT");
                                Toast.makeText(this,
                                        "Error: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);
                    btnRegister.setText("CREATE ACCOUNT");
                    Toast.makeText(this,
                            "Registration failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}