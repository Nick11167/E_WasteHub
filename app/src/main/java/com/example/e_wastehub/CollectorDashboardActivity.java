package com.example.e_wastehub;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.e_wastehub.models.PickupRequest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class CollectorDashboardActivity extends AppCompatActivity {

    private TextView tvCollectorName, tvPendingCount, tvCompletedCount;
    private RecyclerView rvRequests;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String uid;
    private RequestAdapter adapter;
    private final List<PickupRequest> requestList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collector_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        uid = mAuth.getCurrentUser().getUid();

        tvCollectorName = findViewById(R.id.tvCollectorName);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        rvRequests = findViewById(R.id.rvRequests);

        adapter = new RequestAdapter(requestList, "collector", uid, db);
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        rvRequests.setAdapter(adapter);

        loadCollectorName();
        loadAllRequests();

        findViewById(R.id.btnMap).setOnClickListener(v ->
                startActivity(new Intent(this, CollectorMapActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });
    }

    private void loadCollectorName() {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        tvCollectorName.setText(name != null ? name : "Collector");
                    }
                });
    }

    private void loadAllRequests() {
        db.collection("requests")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) return;
                    requestList.clear();
                    int pending = 0, completed = 0;

                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            PickupRequest req = doc.toObject(PickupRequest.class);
                            if (req != null) {
                                req.setRequestId(doc.getId());
                                requestList.add(req);
                                if ("pending".equals(req.getStatus())) pending++;
                                if ("completed".equals(req.getStatus())) completed++;
                            }
                        }
                    }

                    adapter.notifyDataSetChanged();
                    tvPendingCount.setText(String.valueOf(pending));
                    tvCompletedCount.setText(String.valueOf(completed));
                });
    }
}