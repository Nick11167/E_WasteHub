package com.example.e_wastehub;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.e_wastehub.models.PickupRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class CollectorDashboardActivity extends AppCompatActivity {

    private TextView tvCollectorName, tvPendingCount, tvCompletedCount,
            tvCollectorAddress, tvCollectorPincode;
    private RecyclerView rvRequests;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String uid;
    private String collectorPincode = "";
    private RequestAdapter adapter;
    private final List<PickupRequest> requestList = new ArrayList<>();
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collector_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();
        uid   = mAuth.getCurrentUser().getUid();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    101
            );
        }

        tvCollectorName    = findViewById(R.id.tvCollectorName);
        tvPendingCount     = findViewById(R.id.tvPendingCount);
        tvCompletedCount   = findViewById(R.id.tvCompletedCount);
        tvCollectorAddress = findViewById(R.id.tvCollectorAddress);
        tvCollectorPincode = findViewById(R.id.tvCollectorPincode);
        rvRequests         = findViewById(R.id.rvRequests);

        adapter = new RequestAdapter(requestList, "collector", uid, db);
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        rvRequests.setAdapter(adapter);

        // ✅ Range button + tvCurrentRange REMOVED
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });

        loadCollectorData();
    }

    private void loadCollectorData() {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {

                        // Name
                        String name = doc.getString("name");
                        tvCollectorName.setText(name != null ? name : "Collector");

                        // Address — wrap hoga automatically (XML mein maxLines hata diya)
                        String address = doc.getString("address");
                        tvCollectorAddress.setText(
                                address != null && !address.isEmpty()
                                        ? address : "No address added");

                        // Pincode
                        String pincode = doc.getString("pincode");
                        if (pincode != null && !pincode.isEmpty()) {
                            collectorPincode = pincode;
                            tvCollectorPincode.setText("PIN: " + pincode);
                            loadRequestsByPincode();
                        } else {
                            tvCollectorPincode.setText("No pincode");
                            Toast.makeText(this,
                                    "Please update your pincode in profile",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void loadRequestsByPincode() {
        if (collectorPincode.isEmpty()) return;

        db.collection("requests")
                .whereEqualTo("pincode", collectorPincode)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;

                    requestList.clear();
                    int pending = 0, completed = 0;

                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        PickupRequest req = doc.toObject(PickupRequest.class);
                        if (req != null) {
                            req.setRequestId(doc.getId());
                            requestList.add(req);
                            if ("pending".equals(req.getStatus()))   pending++;
                            if ("completed".equals(req.getStatus())) completed++;
                        }
                    }

                    adapter.notifyDataSetChanged();
                    tvPendingCount.setText(String.valueOf(pending));
                    tvCompletedCount.setText(String.valueOf(completed));

                    findViewById(R.id.tvNoRequests).setVisibility(
                            requestList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }
}