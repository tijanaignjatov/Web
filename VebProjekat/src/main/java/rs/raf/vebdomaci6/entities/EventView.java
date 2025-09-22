package rs.raf.vebdomaci6.entities;


import java.time.LocalDateTime;

public class EventView {
    private Long eventId;
    private String sid;
    private LocalDateTime viewedAt;

    public EventView() {}

    public EventView(Long eventId, String sid, LocalDateTime viewedAt) {
        this.eventId = eventId;
        this.sid = sid;
        this.viewedAt = viewedAt;
    }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public String getSid() { return sid; }
    public void setSid(String sid) { this.sid = sid; }
    public LocalDateTime getViewedAt() { return viewedAt; }
    public void setViewedAt(LocalDateTime viewedAt) { this.viewedAt = viewedAt; }


    public String toKey() { return eventId + ":" + sid; }


}
