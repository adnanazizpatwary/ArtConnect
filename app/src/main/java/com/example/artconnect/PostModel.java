package com.example.artconnect;


import java.util.ArrayList;
import java.util.List;

public class PostModel {
    private String postId;
    private String title;
    private String description;
    private String imageUrl;
    private String userId;
    private String username;
    private String userProfileUrl;
    private long timestamp;
    private List<String> likes;

    public List<String> getLikes() {
        return likes;
    }

    public void setLikes(List<String> likes) {
        this.likes = likes;
    }

    public PostModel() {
        likes=new ArrayList<>();
    }

    public PostModel(String postId,String title, String description, String imageUrl, String userId, String username, String userProfileUrl, long timestamp) {
        this.postId=postId;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.userId = userId;
        this.username=username;
        this.userProfileUrl=userProfileUrl;
        this.timestamp = timestamp;
        this.likes=new ArrayList<>();


    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserProfileUrl() {
        return userProfileUrl;
    }

    public void setUserProfileUrl(String userProfileUrl) {
        this.userProfileUrl = userProfileUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
