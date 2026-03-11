package com.example.e_wastehub.models;

import com.google.firebase.Timestamp;

public class PickupRequest {

    private String requestId;
    private String userId;
    private String userName;
    private String userPhone;
    private String ewasteType;
    private String description;
    private String address;
    private String imageUrl;
    private String status;
    private String collectorId;
    private double latitude;
    private double longitude;
    private Timestamp timestamp;   // FIXED
    private int rewardPoints;

    // Empty constructor required for Firestore
    public PickupRequest() {}

    // Getters and Setters
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }

    public String getEwasteType() { return ewasteType; }
    public void setEwasteType(String ewasteType) { this.ewasteType = ewasteType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCollectorId() { return collectorId; }
    public void setCollectorId(String collectorId) { this.collectorId = collectorId; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    // Convert Firestore Timestamp to long for your existing code
    public long getTimestamp() {
        if (timestamp != null) {
            return timestamp.toDate().getTime();
        }
        return 0;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public int getRewardPoints() { return rewardPoints; }
    public void setRewardPoints(int rewardPoints) { this.rewardPoints = rewardPoints; }
}