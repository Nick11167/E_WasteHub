package com.example.e_wastehub;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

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
import java.util.Random;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

    private final List<PickupRequest> requests;
    private final String viewerRole;
    private final String viewerUid;
    private final FirebaseFirestore db;

    public RequestAdapter(List<PickupRequest> requests, String viewerRole,
                          String viewerUid, FirebaseFirestore db) {
        this.requests   = requests;
        this.viewerRole = viewerRole;
        this.viewerUid  = viewerUid;
        this.db         = db;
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

        holder.tvEwasteType.setText(req.getEwasteType() != null
                ? req.getEwasteType() : "Unknown");
        holder.tvAddress.setText(req.getAddress() != null
                ? req.getAddress() : "No address");
        holder.tvStatus.setText(req.getStatus() != null
                ? req.getStatus().toUpperCase() : "PENDING");

        // Date format
        SimpleDateFormat sdf = new SimpleDateFormat(
                "dd MMM, hh:mm a", Locale.getDefault());
        holder.tvDate.setText(sdf.format(new Date(req.getTimestamp())));

        // Status Colors
        int color = Color.GRAY;
        if ("pending".equals(req.getStatus()))
            color = Color.parseColor("#FF8F00");
        else if ("accepted".equals(req.getStatus()))
            color = Color.parseColor("#1565C0");
        else if ("completed".equals(req.getStatus()))
            color = Color.parseColor("#2E7D32");
        holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(color));

        // ✅ Image load — local URI
        // Image load — local URI
        holder.ivEwasteThumb.setImageDrawable(null); // reset recycled image
        holder.ivEwasteThumb.setVisibility(View.GONE);
        holder.tvNoImage.setVisibility(View.VISIBLE);

        String imageUrl = req.getImageUrl();

        if (imageUrl != null && !imageUrl.isEmpty()) {
            try {
                Uri imageUri = Uri.parse(imageUrl);

                holder.ivEwasteThumb.setImageURI(imageUri);
                holder.ivEwasteThumb.setVisibility(View.VISIBLE);
                holder.tvNoImage.setVisibility(View.GONE);

            } catch (Exception e) {
                holder.ivEwasteThumb.setVisibility(View.GONE);
                holder.tvNoImage.setVisibility(View.VISIBLE);
            }
        }
//        String imageUrl = req.getImageUrl();
//        if (imageUrl != null && !imageUrl.isEmpty()) {
//            try {
//                Uri imageUri = Uri.parse(imageUrl);
//                holder.ivEwasteThumb.setImageURI(imageUri);
//                holder.ivEwasteThumb.setVisibility(View.VISIBLE);
//                holder.tvNoImage.setVisibility(View.GONE);   // ✅ ADDED
//            } catch (Exception e) {
//                holder.ivEwasteThumb.setVisibility(View.GONE);
//                holder.tvNoImage.setVisibility(View.VISIBLE); // ✅ ADDED
//            }
//        } else {
//            holder.ivEwasteThumb.setVisibility(View.GONE);
//            holder.tvNoImage.setVisibility(View.VISIBLE);     // ✅ ADDED
//        }

        // Reset buttons
        holder.btnAccept.setVisibility(View.GONE);
        holder.btnComplete.setVisibility(View.GONE);
        holder.btnNavigate.setVisibility(View.GONE);

        if ("collector".equals(viewerRole)) {

            if ("pending".equals(req.getStatus())) {
                holder.btnAccept.setVisibility(View.VISIBLE);
                holder.btnAccept.setEnabled(true);
                holder.btnAccept.setText("ACCEPT");

                holder.btnAccept.setOnClickListener(v -> {
                    holder.btnAccept.setEnabled(false);
                    holder.btnAccept.setText("Accepting...");

                    Map<String, Object> update = new HashMap<>();
                    update.put("status", "accepted");
                    update.put("collectorId", viewerUid);

                    db.collection("requests")
                            .document(req.getRequestId())
                            .update(update)
                            .addOnSuccessListener(aVoid -> {
                                req.setStatus("accepted");
                                req.setCollectorId(viewerUid);
                                int pos = holder.getAdapterPosition();
                                if (pos != RecyclerView.NO_POSITION) {
                                    notifyItemChanged(pos);
                                }
                                Toast.makeText(holder.itemView.getContext(),
                                        "Request Accepted!",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                holder.btnAccept.setEnabled(true);
                                holder.btnAccept.setText("ACCEPT");
                                Toast.makeText(holder.itemView.getContext(),
                                        "Failed: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            });
                });

            } else if ("accepted".equals(req.getStatus())
                    && viewerUid.equals(req.getCollectorId())) {

                holder.btnNavigate.setVisibility(View.VISIBLE);
                holder.btnComplete.setVisibility(View.VISIBLE);

                holder.btnNavigate.setOnClickListener(v -> {
                    String uri = String.format(Locale.ENGLISH,
                            "google.navigation:q=%f,%f",
                            req.getLatitude(), req.getLongitude());
                    Intent intent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse(uri));
                    intent.setPackage("com.google.android.apps.maps");
                    holder.itemView.getContext().startActivity(intent);
                });

                holder.btnComplete.setOnClickListener(v -> {
                    holder.btnComplete.setEnabled(false);
                    holder.btnComplete.setText("Completing...");
                    completeRequest(req, holder);
                });
            }
        }
    }

    private void completeRequest(PickupRequest req, ViewHolder holder) {
        int points = new Random().nextInt(91) + 10;

        db.collection("requests")
                .document(req.getRequestId())
                .update("status", "completed", "rewardPoints", points)
                .addOnSuccessListener(aVoid -> {
                    db.collection("users")
                            .document(req.getUserId())
                            .update("rewardPoints", FieldValue.increment(points));

                    req.setStatus("completed");
                    int pos = holder.getAdapterPosition();
                    if (pos != RecyclerView.NO_ID) {
                        notifyItemChanged(pos);
                    }
                    Toast.makeText(holder.itemView.getContext(),
                            "Completed! Awarded " + points + " points!",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    holder.btnComplete.setEnabled(true);
                    holder.btnComplete.setText("COMPLETE");
                    Toast.makeText(holder.itemView.getContext(),
                            "Failed: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStatus, tvDate, tvEwasteType, tvAddress;
        TextView tvNoImage;                                    // ✅ ADDED
        ImageView ivEwasteThumb;
        MaterialButton btnAccept, btnComplete, btnNavigate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStatus      = itemView.findViewById(R.id.tvStatus);
            tvDate        = itemView.findViewById(R.id.tvDate);
            tvEwasteType  = itemView.findViewById(R.id.tvEwasteType);
            tvAddress     = itemView.findViewById(R.id.tvAddress);
            tvNoImage     = itemView.findViewById(R.id.tvNoImage);  // ✅ ADDED
            ivEwasteThumb = itemView.findViewById(R.id.ivEwasteThumb);
            btnAccept     = itemView.findViewById(R.id.btnAccept);
            btnComplete   = itemView.findViewById(R.id.btnComplete);
            btnNavigate   = itemView.findViewById(R.id.btnNavigate);
        }
    }
}