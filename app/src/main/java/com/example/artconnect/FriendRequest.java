package com.example.artconnect;

public class FriendRequest {
    private String senderId;
    private String receiverId;
    private String status;
    private long timestamp;
    public FriendRequest() {
    }

    public FriendRequest(String senderId, String receiverId, String status, long timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getStatus() {
        return status;
    }

    public long getTimestamp() {
        return timestamp;
    }
    public void setStatus(String status){
        this.status=status;
    }
}
