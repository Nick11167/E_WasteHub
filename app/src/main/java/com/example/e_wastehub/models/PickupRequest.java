package com.example.e_wastehub.models;

public class PickupRequest {
    private String requestId;
    private String userId;
    private String userName;
    private String userPhone;
    private String collectorId;
    private String ewasteType;
    private String description;
    private String address;
    private String imageUrl;
    private String status;
    private double latitude;
    private double longitude;
    private long timestamp;
    private int rewardPoints;

    public PickupRequest() {}

    public PickupRequest(String userId, String userName, String userPhone,
                         String ewasteType, String description, String address,
                         String imageUrl, double latitude, double longitude) {
        this.userId = userId;
        this.userName = userName;
        this.userPhone = userPhone;
        this.ewasteType = ewasteType;
        this.description = description;
        this.address = address;
        this.imageUrl = imageUrl;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = "pending";
        this.timestamp = System.currentTimeMillis();
        this.rewardPoints = 50;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }
    public String getCollectorId() { return collectorId; }
    public void setCollectorId(String collectorId) { this.collectorId = collectorId; }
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
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public int getRewardPoints() { return rewardPoints; }
    public void setRewardPoints(int rewardPoints) { this.rewardPoints = rewardPoints; }
}
