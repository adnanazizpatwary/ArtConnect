package com.example.artconnect;

public class CommentModel {
    private String commentId;
    private String postId;
    private String userId;
    private String username;
    private String userProfileUrl;

    private String comment;

    private long timestamp;

    public CommentModel() {
    }

    public CommentModel(String commentId,String postId,String userId,String username,String userProfileUrl, String comment,  long timestamp) {
        this.commentId = commentId;
        this.postId=postId;
        this.userId = userId;
        this.username=username;
        this.userProfileUrl=userProfileUrl;
        this.comment = comment;
        this.timestamp = timestamp;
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

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getCommentId() {
        return commentId;
    }

    public void setCommentId(String commentId) {
        this.commentId = commentId;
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
