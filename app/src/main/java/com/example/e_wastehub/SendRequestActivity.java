package com.example.e_wastehub;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class SendRequestActivity extends AppCompatActivity {

    private TextInputEditText etEwasteType, etDescription, etAddress, etPincode;
    private MaterialButton btnSubmit;
    private ImageView ivEwasteImage;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FusedLocationProviderClient fusedLocationClient;

    private Uri selectedImageUri = null;
    private double currentLat = 0.0, currentLng = 0.0;

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivEwasteImage.setImageURI(uri);
                    ivEwasteImage.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_request);

        mAuth  = FirebaseAuth.getInstance();
        db     = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        etEwasteType  = findViewById(R.id.etEwasteType);
        etDescription = findViewById(R.id.etDescription);
        etAddress     = findViewById(R.id.etAddress);
        etPincode     = findViewById(R.id.etPincode);
        btnSubmit     = findViewById(R.id.btnSubmit);
        ivEwasteImage = findViewById(R.id.ivEwasteImage);
        progressBar   = findViewById(R.id.progressBar);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.cardUpload).setOnClickListener(v ->
                checkPermissionAndPickImage());

        getLastLocation();
        prefillUserAddress();

        btnSubmit.setOnClickListener(v -> validateAndSubmit());
    }

    private void prefillUserAddress() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String address = doc.getString("address");
                        String pincode = doc.getString("pincode");

                        if (address != null && !address.isEmpty())
                            etAddress.setText(address);

                        if (pincode != null && !pincode.isEmpty())
                            etPincode.setText(pincode);
                    }
                });
    }

    private void checkPermissionAndPickImage() {
        String permission = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{permission}, 100);

        } else {
            imagePickerLauncher.launch("image/*");
        }
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            currentLat = location.getLatitude();
                            currentLng = location.getLongitude();
                        }
                    });

        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    101);
        }
    }

    private void validateAndSubmit() {

        String type    = etEwasteType.getText().toString().trim();
        String desc    = etDescription.getText().toString().trim();
        String addr    = etAddress.getText().toString().trim();
        String pincode = etPincode.getText().toString().trim();

        if (TextUtils.isEmpty(type)) {
            etEwasteType.setError("E-waste type required");
            return;
        }

        if (TextUtils.isEmpty(addr)) {
            etAddress.setError("Address required");
            return;
        }

        if (pincode.length() != 6) {
            etPincode.setError("Enter valid 6-digit pincode");
            return;
        }

        btnSubmit.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        // Development fix: store URI string directly
        String imageUriString = selectedImageUri != null
                ? selectedImageUri.toString()
                : "";

        String uid = mAuth.getUid();
        if (uid == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {

                    String uName  = doc.getString("name");
                    String uPhone = doc.getString("phone");

                    saveToFirestore(type, desc, addr, pincode,
                            imageUriString, uName, uPhone);
                });
    }

    private void saveToFirestore(String type, String desc, String addr,
                                 String pincode, String imageUri,
                                 String uName, String uPhone) {

        String requestId = db.collection("requests").document().getId();

        Map<String, Object> req = new HashMap<>();
        req.put("requestId", requestId);
        req.put("userId", mAuth.getUid());
        req.put("userName", uName);
        req.put("userPhone", uPhone);
        req.put("ewasteType", type);
        req.put("description", desc);
        req.put("address", addr);
        req.put("pincode", pincode);
        req.put("imageUrl", imageUri);
        req.put("latitude", currentLat);
        req.put("longitude", currentLng);
        req.put("status", "pending");
        req.put("timestamp", new Date());

        db.collection("requests").document(requestId).set(req)
                .addOnSuccessListener(aVoid -> {

                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(this,
                            "Request Sent Successfully!",
                            Toast.LENGTH_LONG).show();

                    // return result to dashboard so it refreshes
                    setResult(RESULT_OK, new Intent());
                    finish();
                })

                .addOnFailureListener(e -> {

                    progressBar.setVisibility(View.GONE);
                    btnSubmit.setEnabled(true);

                    Toast.makeText(this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}