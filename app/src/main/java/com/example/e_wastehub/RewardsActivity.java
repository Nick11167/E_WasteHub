package com.example.e_wastehub;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RewardsActivity extends AppCompatActivity {

    private TextView tvTotalPoints, tvItemsRecycled;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rewards);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvTotalPoints = findViewById(R.id.tvTotalPoints);
        tvItemsRecycled = findViewById(R.id.tvItemsRecycled);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadRewards();
    }

    private void loadRewards() {
        String uid = mAuth.getCurrentUser().getUid();

        // Load points
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Long points = doc.getLong("rewardPoints");
                        tvTotalPoints.setText(String.valueOf(points != null ? points : 0));
                    }
                });

        // Count completed requests
        db.collection("requests")
                .whereEqualTo("userId", uid)
                .whereEqualTo("status", "completed")
                .get()
                .addOnSuccessListener(snapshots -> {
                    int count = snapshots.size();
                    tvItemsRecycled.setText(count + " items recycled");
                });
    }
}