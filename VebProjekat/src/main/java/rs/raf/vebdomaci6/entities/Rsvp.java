package rs.raf.vebdomaci6.entities;

import java.time.LocalDateTime;
import java.util.Objects;

public class Rsvp {

    private Long id;
    private Long eventId;
    private Long userId;
    private LocalDateTime createdAt;

    public Rsvp() {
    }

    public Rsvp(Long id, Long eventId, Long userId, LocalDateTime createdAt) {
        this.id = id;
        this.eventId = eventId;
        this.userId = userId;
        this.createdAt = createdAt;
    }

    public Rsvp(Long eventId, Long userId) {
        this.eventId = eventId;
        this.userId = userId;
        this.createdAt = LocalDateTime.now();
    }


    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Long getEventId() {
        return eventId;
    }
    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rsvp)) return false;
        Rsvp other = (Rsvp) o;
        if (id != null && other.id != null) {
            return Objects.equals(id, other.id);
        }
        return Objects.equals(eventId, other.eventId) &&
                Objects.equals(userId, other.userId);
    }

    @Override
    public int hashCode() {
        return (id != null) ? Objects.hash(id) : Objects.hash(eventId, userId);
    }

    @Override
    public String toString() {
        return "Rsvp{" +
                "id=" + id +
                ", eventId=" + eventId +
                ", userId=" + userId +
                ", createdAt=" + createdAt +
                '}';
    }
}
