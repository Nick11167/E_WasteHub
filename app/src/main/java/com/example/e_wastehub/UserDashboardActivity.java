package com.example.e_wastehub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.e_wastehub.models.PickupRequest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class UserDashboardActivity extends AppCompatActivity {

    private TextView tvUserName, tvPoints;
    private CardView cardSendRequest, cardRewards;
    private RecyclerView rvRequests;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String uid;
    private RequestAdapter adapter;
    private final List<PickupRequest> requestList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        uid = mAuth.getCurrentUser().getUid();

        tvUserName = findViewById(R.id.tvUserName);
        tvPoints = findViewById(R.id.tvPoints);
        cardSendRequest = findViewById(R.id.cardSendRequest);
        cardRewards = findViewById(R.id.cardRewards);
        rvRequests = findViewById(R.id.rvRequests);

        adapter = new RequestAdapter(requestList, "user", uid, db);
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        rvRequests.setAdapter(adapter);

        loadUserData();
        loadRequests();

        cardSendRequest.setOnClickListener(v ->
                startActivity(new Intent(this, SendRequestActivity.class)));

        cardRewards.setOnClickListener(v ->
                startActivity(new Intent(this, RewardsActivity.class)));

        findViewById(R.id.btnViewRewards).setOnClickListener(v ->
                startActivity(new Intent(this, RewardsActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
        loadRequests();
    }

    private void loadUserData() {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        Long points = doc.getLong("rewardPoints");
                        tvUserName.setText(name != null ? name : "User");
                        tvPoints.setText((points != null ? points : 0) + " Points");
                    }
                });
    }

    private void loadRequests() {
        db.collection("requests")
                .whereEqualTo("userId", uid)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) return;
                    requestList.clear();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            PickupRequest req = doc.toObject(PickupRequest.class);
                            if (req != null) {
                                req.setRequestId(doc.getId());
                                requestList.add(req);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();

                    View layoutEmpty = findViewById(R.id.layoutEmpty);
                    if (layoutEmpty != null) {
                        layoutEmpty.setVisibility(requestList.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
    }
}