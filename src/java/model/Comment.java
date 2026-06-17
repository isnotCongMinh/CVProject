package model;

import java.time.LocalDateTime;

public class Comment {
    private String commentId;
    private String postId;
    private String userCreated;
    private User user;
    private String content;
    private LocalDateTime createdAt;


    public Comment() {}
    public Comment(String commentId, String postId, String userCreated, String content) {
        this.commentId = commentId;
        this.postId = postId;
        this.userCreated = userCreated;
        this.content = content;
    }



    public String getCommentId() { return commentId; }
    public void setCommentId(String commentId) { this.commentId = commentId; }

    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }

    public String getUserCreated() { return userCreated; }
    public void setUserCreated(String userCreated) { this.userCreated = userCreated; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }


    @Override
    public String toString() {
        return "Comment{" +
                "commentId='" + commentId + '\'' +
                ", postId='" + postId + '\'' +
                ", userCreated='" + userCreated + '\'' +
                ", content='" + content + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
