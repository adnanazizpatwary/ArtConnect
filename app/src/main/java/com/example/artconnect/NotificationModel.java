package com.example.artconnect;

public class NotificationModel {
    private String notificationId;
    private String userId;
    private String userProfileUrl;
    private String username;
    private String type;

    private String postId;
    private long timestamp;

    public NotificationModel() {
    }

    public NotificationModel(String notificationId, String userId, String userProfileUrl, String username, String type, String postId, long timestamp) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.userProfileUrl = userProfileUrl;
        this.username = username;
        this.type = type;
        this.postId = postId;
        this.timestamp = timestamp;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserProfileUrl() {
        return userProfileUrl;
    }

    public void setUserProfileUrl(String userProfileUrl) {
        this.userProfileUrl = userProfileUrl;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
