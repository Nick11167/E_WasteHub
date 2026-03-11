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
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class UserDashboardActivity extends AppCompatActivity {

    private TextView tvUserName, tvPoints, tvUserAddress, tvUserPincode;
    private RecyclerView rvRequests;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String uid;

    private RequestAdapter adapter;
    private final List<PickupRequest> requestList = new ArrayList<>();

    private ListenerRegistration userListener, requestListener;

    private static final int REQUEST_SEND = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        uid = mAuth.getCurrentUser().getUid();

        tvUserName = findViewById(R.id.tvUserName);
        tvPoints = findViewById(R.id.tvPoints);
        tvUserAddress = findViewById(R.id.tvUserAddress);
        tvUserPincode = findViewById(R.id.tvUserPincode);
        rvRequests = findViewById(R.id.rvRequests);

        adapter = new RequestAdapter(requestList, "user", uid, db);
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        rvRequests.setAdapter(adapter);

        // Open Send Request and wait for result
        findViewById(R.id.cardSendRequest).setOnClickListener(v ->
                startActivityForResult(
                        new Intent(this, SendRequestActivity.class),
                        REQUEST_SEND
                ));

        findViewById(R.id.cardRewards).setOnClickListener(v ->
                startActivity(new Intent(this, RewardsActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });

        listenToUserData();
        loadRequests();
    }

    private void listenToUserData() {

        userListener = db.collection("users")
                .document(uid)
                .addSnapshotListener((doc, e) -> {

                    if (e != null || doc == null || !doc.exists()) return;

                    tvUserName.setText("Hi, " + doc.getString("name"));

                    Long points = doc.getLong("rewardPoints");
                    tvPoints.setText((points != null ? points : 0) + " Points");

                    String address = doc.getString("address");
                    if (tvUserAddress != null) {
                        tvUserAddress.setText(address != null ? address : "No address added");
                    }

                    String pincode = doc.getString("pincode");
                    if (tvUserPincode != null) {
                        tvUserPincode.setText(pincode != null ? "PIN: " + pincode : "No pincode added");
                    }
                });
    }

    private void loadRequests() {

        // remove previous listener to avoid duplicates
        if (requestListener != null) {
            requestListener.remove();
        }

        requestListener = db.collection("requests")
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

                    findViewById(R.id.tvEmpty).setVisibility(
                            requestList.isEmpty() ? View.VISIBLE : View.GONE
                    );
                });
    }

    // Refresh dashboard when returning from SendRequestActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_SEND && resultCode == RESULT_OK) {
            loadRequests();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (userListener != null) userListener.remove();
        if (requestListener != null) requestListener.remove();
    }
}