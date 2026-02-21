package com.example.e_wastehub;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.e_wastehub.models.PickupRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class SendRequestActivity extends AppCompatActivity {

    private TextInputEditText etEwasteType, etDescription, etAddress;
    private MaterialButton btnSubmit;
    private CardView cardUpload;
    private ImageView ivEwasteImage;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private StorageReference storageRef;

    private Uri selectedImageUri = null;
    private String uploadedImageUrl = "";

    // Image picker launcher
    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivEwasteImage.setImageURI(uri);
                    ivEwasteImage.setVisibility(android.view.View.VISIBLE);
                    findViewById(R.id.layoutUploadPlaceholder).setVisibility(android.view.View.GONE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_request);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference("ewaste_images");

        etEwasteType = findViewById(R.id.etEwasteType);
        etDescription = findViewById(R.id.etDescription);
        etAddress = findViewById(R.id.etAddress);
        btnSubmit = findViewById(R.id.btnSubmit);
        cardUpload = findViewById(R.id.cardUpload);
        ivEwasteImage = findViewById(R.id.ivEwasteImage);

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Image upload tap
        cardUpload.setOnClickListener(v -> checkPermissionAndPickImage());

        // Submit
        btnSubmit.setOnClickListener(v -> validateAndSubmit());
    }

    private void checkPermissionAndPickImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 100);
            } else {
                imagePickerLauncher.launch("image/*");
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
            } else {
                imagePickerLauncher.launch("image/*");
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            imagePickerLauncher.launch("image/*");
        }
    }

    private void validateAndSubmit() {
        String ewasteType = etEwasteType.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (TextUtils.isEmpty(ewasteType)) {
            etEwasteType.setError("Please enter e-waste type");
            etEwasteType.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(address)) {
            etAddress.setError("Please enter pickup address");
            etAddress.requestFocus();
            return;
        }

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Submitting...");

        if (selectedImageUri != null) {
            // Upload image first, then submit
            uploadImageAndSubmit(ewasteType, description, address);
        } else {
            // Submit without image
            submitRequest(ewasteType, description, address, "");
        }
    }

    private void uploadImageAndSubmit(String ewasteType, String description, String address) {
        String imageName = UUID.randomUUID().toString() + ".jpg";
        StorageReference imageRef = storageRef.child(imageName);

        imageRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        submitRequest(ewasteType, description, address, uri.toString());
                    });
                })
                .addOnFailureListener(e -> {
                    // If image upload fails, still submit without image
                    Toast.makeText(this, "Image upload failed, submitting without image", Toast.LENGTH_SHORT).show();
                    submitRequest(ewasteType, description, address, "");
                });
    }

    private void submitRequest(String ewasteType, String description, String address, String imageUrl) {
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    String userName = doc.getString("name");
                    String userPhone = doc.getString("phone");

                    PickupRequest request = new PickupRequest(
                            uid, userName, userPhone,
                            ewasteType, description, address,
                            imageUrl, 0.0, 0.0
                    );

                    db.collection("requests").add(request)
                            .addOnSuccessListener(docRef -> {
                                Toast.makeText(this, "✅ Request submitted successfully!", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                btnSubmit.setEnabled(true);
                                btnSubmit.setText("🚀  SUBMIT REQUEST");
                                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                });
    }
}