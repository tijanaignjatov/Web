package rs.raf.vebdomaci6.entities;


import java.time.LocalDateTime;

public class CommentReaction {
    private Long commentId;
    private String sid;
    private int value;
    private LocalDateTime createdAt;

    public CommentReaction() {}

    public CommentReaction(Long commentId, String sid, int value, LocalDateTime createdAt) {
        this.commentId = commentId;
        this.sid = sid;
        this.value = value;
        this.createdAt = createdAt;
    }

    public Long getCommentId() { return commentId; }
    public void setCommentId(Long commentId) { this.commentId = commentId; }
    public String getSid() { return sid; }
    public void setSid(String sid) { this.sid = sid; }
    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
