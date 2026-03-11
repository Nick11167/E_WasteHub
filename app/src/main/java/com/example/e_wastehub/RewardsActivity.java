package com.example.e_wastehub;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class RewardsActivity extends AppCompatActivity {

    private TextView tvTotalPoints, tvItemsRecycled;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ListenerRegistration userListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rewards);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvTotalPoints = findViewById(R.id.tvTotalPoints);
        tvItemsRecycled = findViewById(R.id.tvItemsRecycled);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        listenToRewards();
    }

    private void listenToRewards() {
        String uid = mAuth.getCurrentUser().getUid();

        // Points update real-time from user profile
        userListener = db.collection("users").document(uid)
                .addSnapshotListener((doc, e) -> {
                    if (e != null || doc == null || !doc.exists()) return;
                    Long points = doc.getLong("rewardPoints");
                    tvTotalPoints.setText(String.valueOf(points != null ? points : 0));
                });

        // Count only "completed" requests for this user
        db.collection("requests")
                .whereEqualTo("userId", uid)
                .whereEqualTo("status", "completed")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;
                    int count = snapshots.size();
                    tvItemsRecycled.setText(count + " items safely recycled 🌱");
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userListener != null) userListener.remove();
    }
}