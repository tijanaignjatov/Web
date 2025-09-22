package rs.raf.vebdomaci6.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;


public class Event {
    private Long id;
    private String title;
    private String description;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime startsAt;
    private String location;
    private Integer viewsCount;
    private transient java.util.List<String> tags;    private Integer maxCapacity;
    private Long authorId;
    private Long categoryId;
    private transient String categoryName;
    private Integer likes;
    private Integer dislikes;
    private transient Integer likesCount;
    private String authorEmail;

    private transient Integer dislikesCount;

    public Event() {}

    public Event(Long id, String title, String description, LocalDateTime createdAt,
                 LocalDateTime startsAt, String location, Integer viewsCount,
                 Integer maxCapacity, Long authorId, Long categoryId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        this.startsAt = startsAt;
        this.location = location;
        this.viewsCount = viewsCount;
        this.maxCapacity = maxCapacity;
        this.authorId = authorId;
        this.categoryId = categoryId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Integer getViewsCount() { return viewsCount; }
    public void setViewsCount(Integer viewsCount) { this.viewsCount = viewsCount; }

    public Integer getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(Integer maxCapacity) { this.maxCapacity = maxCapacity; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }


    public boolean hasCapacityLimit() { return maxCapacity != null; }
    public boolean isFull(int currentRsvpCount) {
        return hasCapacityLimit() && currentRsvpCount >= maxCapacity;
    }

    public java.util.List<String> getTags() { return tags; }
    public void setTags(java.util.List<String> tags) { this.tags = tags; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }


    public Integer getLikes() {
        return likes;
    }

    public void setLikes(Integer likes) {
        this.likes = likes;
    }

    public Integer getDislikes() {
        return dislikes;
    }

    public void setDislikes(Integer dislikes) {
        this.dislikes = dislikes;
    }

    public Integer getLikesCount() { return likesCount; }
    public void setLikesCount(Integer likesCount) { this.likesCount = likesCount; }

    public Integer getDislikesCount() { return dislikesCount; }
    public void setDislikesCount(Integer dislikesCount) { this.dislikesCount = dislikesCount;}


    public String getAuthorEmail() {
        return authorEmail;
    }

    public void setAuthorEmail(String authorEmail) {
        this.authorEmail = authorEmail;
    }
}
