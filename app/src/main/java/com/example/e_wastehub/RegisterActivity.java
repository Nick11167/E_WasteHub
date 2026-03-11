package com.example.e_wastehub;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etAddress, etPincode;
    // ✅ etPhone REMOVED
    private RadioButton rbUser, rbCollector;
    private MaterialButton btnRegister;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();

        etName     = findViewById(R.id.etName);
        etEmail    = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etAddress  = findViewById(R.id.etAddress);
        etPincode  = findViewById(R.id.etPincode);
        rbUser     = findViewById(R.id.rbUser);
        rbCollector= findViewById(R.id.rbCollector);
        btnRegister= findViewById(R.id.btnRegister);
        progressBar= findViewById(R.id.progressBar);
        // ✅ etPhone findViewById REMOVED

        btnRegister.setOnClickListener(v -> registerUser());
        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name     = etName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String address  = etAddress.getText().toString().trim();
        String pincode  = etPincode.getText().toString().trim();
        String role     = rbCollector.isChecked() ? "collector" : "user";
        // ✅ phone variable REMOVED

        if (TextUtils.isEmpty(name))    { etName.setError("Name required");     return; }
        if (TextUtils.isEmpty(email))   { etEmail.setError("Email required");   return; }
        if (password.length() < 6)      { etPassword.setError("Min 6 characters"); return; }
        if (TextUtils.isEmpty(address)) { etAddress.setError("Address required"); return; }
        if (pincode.length() != 6)      { etPincode.setError("Enter valid 6-digit pincode"); return; }
        // ✅ phone validation REMOVED

        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();

                    Map<String, Object> userData = new HashMap<>();
                    userData.put("uid",          uid);
                    userData.put("name",         name);
                    userData.put("email",        email);
                    userData.put("address",      address);
                    userData.put("pincode",      pincode);
                    userData.put("role",         role);
                    userData.put("rewardPoints", 0);
                    userData.put("isAdmin",      false);
                    // ✅ phone field REMOVED

                    if (role.equals("collector")) {
                        userData.put("serviceRange", 10.0);
                        userData.put("status",       "online");
                    }

                    db.collection("users").document(uid).set(userData)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this,
                                        "Registration Successful!",
                                        Toast.LENGTH_SHORT).show();
                                navigateDashboard(role);
                            })
                            .addOnFailureListener(e -> resetButton(e.getMessage()));
                })
                .addOnFailureListener(e -> resetButton(e.getMessage()));
    }

    private void navigateDashboard(String role) {
        if ("collector".equals(role)) {
            startActivity(new Intent(this, CollectorDashboardActivity.class));
        } else {
            startActivity(new Intent(this, UserDashboardActivity.class));
        }
        finishAffinity();
    }

    private void resetButton(String error) {
        progressBar.setVisibility(View.GONE);
        btnRegister.setEnabled(true);
        Toast.makeText(this, "Error: " + error, Toast.LENGTH_SHORT).show();
    }
}