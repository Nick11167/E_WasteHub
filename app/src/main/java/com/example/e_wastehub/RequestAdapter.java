package com.example.e_wastehub;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.e_wastehub.models.PickupRequest;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

    private final List<PickupRequest> requests;
    private final String viewerRole; // "user" or "collector"
    private final String viewerUid;
    private final FirebaseFirestore db;

    public RequestAdapter(List<PickupRequest> requests, String viewerRole,
                          String viewerUid, FirebaseFirestore db) {
        this.requests = requests;
        this.viewerRole = viewerRole;
        this.viewerUid = viewerUid;
        this.db = db;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PickupRequest req = requests.get(position);

        holder.tvEwasteType.setText(req.getEwasteType() != null ? req.getEwasteType() : "Unknown");
        holder.tvDescription.setText(req.getDescription() != null ? req.getDescription() : "No description");
        holder.tvAddress.setText(req.getAddress() != null ? req.getAddress() : "No address");

        // Format date
        if (req.getTimestamp() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
            holder.tvDate.setText(sdf.format(new Date(req.getTimestamp())));
        }

        // Status chip
        setStatusChip(holder.tvStatus, req.getStatus());

        // Load image if available
        if (req.getImageUrl() != null && !req.getImageUrl().isEmpty()) {
            Glide.with(holder.ivEwasteThumb.getContext())
                    .load(req.getImageUrl())
                    .centerCrop()
                    .into(holder.ivEwasteThumb);
        }

        // Show buttons based on role and status
        holder.btnAccept.setVisibility(View.GONE);
        holder.btnComplete.setVisibility(View.GONE);
        holder.tvDoneLabel.setVisibility(View.GONE);

        if ("collector".equals(viewerRole)) {
            if ("pending".equals(req.getStatus())) {
                holder.btnAccept.setVisibility(View.VISIBLE);
                holder.btnAccept.setOnClickListener(v -> acceptRequest(req, holder));
            } else if ("accepted".equals(req.getStatus())) {
                // Only show Complete if this collector accepted it
                if (viewerUid.equals(req.getCollectorId())) {
                    holder.btnComplete.setVisibility(View.VISIBLE);
                    holder.btnComplete.setOnClickListener(v -> completeRequest(req, holder));
                }
            } else if ("completed".equals(req.getStatus())) {
                holder.tvDoneLabel.setVisibility(View.VISIBLE);
            }
        }
    }

    private void setStatusChip(TextView tvStatus, String status) {
        if (status == null) return;
        switch (status) {
            case "pending":
                tvStatus.setText("⏳ PENDING");
                tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF8F00")));
                break;
            case "accepted":
                tvStatus.setText("✅ ACCEPTED");
                tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1565C0")));
                break;
            case "completed":
                tvStatus.setText("🏁 COMPLETED");
                tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
                break;
        }
    }

    private void acceptRequest(PickupRequest req, ViewHolder holder) {
        holder.btnAccept.setEnabled(false);
        holder.btnAccept.setText("Accepting...");

        Map<String, Object> update = new HashMap<>();
        update.put("status", "accepted");
        update.put("collectorId", viewerUid);

        db.collection("requests").document(req.getRequestId())
                .update(update)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(holder.itemView.getContext(),
                            "Request accepted! 🚛", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    holder.btnAccept.setEnabled(true);
                    holder.btnAccept.setText("✅ Accept");
                    Toast.makeText(holder.itemView.getContext(),
                            "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void completeRequest(PickupRequest req, ViewHolder holder) {
        holder.btnComplete.setEnabled(false);
        holder.btnComplete.setText("Completing...");

        Map<String, Object> update = new HashMap<>();
        update.put("status", "completed");

        db.collection("requests").document(req.getRequestId())
                .update(update)
                .addOnSuccessListener(aVoid -> {
                    // Award points to the user
                    db.collection("users").document(req.getUserId())
                            .update("rewardPoints", FieldValue.increment(req.getRewardPoints()))
                            .addOnSuccessListener(v2 -> {
                                Toast.makeText(holder.itemView.getContext(),
                                        "🎉 Collection complete! User earned " + req.getRewardPoints() + " points!",
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    holder.btnComplete.setEnabled(true);
                    holder.btnComplete.setText("🏁 Complete");
                    Toast.makeText(holder.itemView.getContext(),
                            "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStatus, tvDate, tvEwasteType, tvDescription, tvAddress, tvDoneLabel;
        ImageView ivEwasteThumb;
        MaterialButton btnAccept, btnComplete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvEwasteType = itemView.findViewById(R.id.tvEwasteType);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvDoneLabel = itemView.findViewById(R.id.tvDoneLabel);
            ivEwasteThumb = itemView.findViewById(R.id.ivEwasteThumb);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnComplete = itemView.findViewById(R.id.btnComplete);
        }
    }
}