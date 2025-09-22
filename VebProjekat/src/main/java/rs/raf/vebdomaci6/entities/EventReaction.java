package rs.raf.vebdomaci6.entities;

import java.time.LocalDateTime;

public class EventReaction {
    private Long eventId;
    private String sid;
    private int value;
    private LocalDateTime createdAt;

    public EventReaction() {}

    public EventReaction(Long eventId, String sid, int value, LocalDateTime createdAt) {
        this.eventId = eventId;
        this.sid = sid;
        this.value = value;
        this.createdAt = createdAt;
    }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public String getSid() { return sid; }
    public void setSid(String sid) { this.sid = sid; }
    public int getValue() { return value; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void setValue(int value) {
        if (value != -1 && value != 1)
            throw new IllegalArgumentException("Reaction value must be -1 or 1");
        this.value = value;
    }
    public boolean isLike() { return value == 1; }
    public boolean isDislike() { return value == -1; }



}
