package com.example.e_wastehub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvAdminName, tvTotalUsers, tvTotalCollectors, tvTotalWaste;
    private RecyclerView rvAdminRequests;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private RequestAdapter adapter;
    private final List<PickupRequest> globalRequests = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();

        tvAdminName       = findViewById(R.id.tvAdminName);
        tvTotalUsers      = findViewById(R.id.tvTotalUsers);
        tvTotalCollectors = findViewById(R.id.tvTotalCollectors);
        tvTotalWaste      = findViewById(R.id.tvTotalWaste);
        rvAdminRequests   = findViewById(R.id.rvAdminRequests);

        adapter = new RequestAdapter(globalRequests, "admin",
                mAuth.getCurrentUser().getUid(), db);
        rvAdminRequests.setLayoutManager(new LinearLayoutManager(this));
        rvAdminRequests.setAdapter(adapter);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });

        loadAdminName();
        fetchStats();
        fetchAllRequests();
    }

    private void loadAdminName() {
        String uid = mAuth.getCurrentUser().getUid();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && tvAdminName != null) {
                        String name = doc.getString("name");
                        tvAdminName.setText("Admin: " +
                                (name != null ? name : "Admin"));
                    }
                });
    }

    private void fetchStats() {
        db.collection("users").get()
                .addOnSuccessListener(snapshots -> {
                    int users = 0, collectors = 0;
                    for (DocumentSnapshot doc : snapshots) {
                        String role = doc.getString("role");
                        if ("user".equals(role)) users++;
                        else if ("collector".equals(role)) collectors++;
                    }
                    tvTotalUsers.setText(String.valueOf(users));
                    tvTotalCollectors.setText(String.valueOf(collectors));
                });

        db.collection("requests").get()
                .addOnSuccessListener(snapshots ->
                        tvTotalWaste.setText(String.valueOf(snapshots.size())));
    }

    private void fetchAllRequests() {
        db.collection("requests")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;
                    globalRequests.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        PickupRequest req = doc.toObject(PickupRequest.class);
                        if (req != null) {
                            req.setRequestId(doc.getId());
                            globalRequests.add(req);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    fetchStats(); // auto refresh
                });
    }
}