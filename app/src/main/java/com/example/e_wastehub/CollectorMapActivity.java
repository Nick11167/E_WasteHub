package com.example.e_wastehub;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.e_wastehub.models.PickupRequest;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class CollectorMapActivity extends AppCompatActivity {

    private RecyclerView rvMapRequests;
    private FirebaseFirestore db;
    private RequestAdapter adapter;
    private final List<PickupRequest> requestList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collector_map);

        db = FirebaseFirestore.getInstance();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvMapRequests = findViewById(R.id.rvMapRequests);
        adapter = new RequestAdapter(requestList, "collector",
                "", db);
        rvMapRequests.setLayoutManager(new LinearLayoutManager(this));
        rvMapRequests.setAdapter(adapter);

        loadPendingRequests();
    }

    private void loadPendingRequests() {
        db.collection("requests")
                .whereEqualTo("status", "pending")
                .get()
                .addOnSuccessListener(snapshots -> {
                    requestList.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        PickupRequest req = doc.toObject(PickupRequest.class);
                        if (req != null) {
                            req.setRequestId(doc.getId());
                            requestList.add(req);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this,
                            requestList.size() + " pending requests found",
                            Toast.LENGTH_SHORT).show();
                });
    }
}