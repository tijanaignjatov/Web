package rs.raf.vebdomaci6.repositories.event;

import rs.raf.vebdomaci6.entities.Event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepository {
    Optional<Event> findById(Long id);
    List<Event> findAll(int limit, int offset);
    List<Event> findByCategory(Long categoryId, int limit, int offset);
    List<Event> findByTag(String tagName, int limit, int offset);
    List<Event> search(String query, Long categoryId, LocalDateTime from, LocalDateTime to, int limit, int offset);

    Long create(Event e);
    boolean update(Event e);
    boolean delete(Long id);

    Event insert(Event e);

    boolean incrementViews(Long eventId);

    boolean addTag(Long eventId, Long tagId);
    boolean removeTag(Long eventId, Long tagId);

    int countAll();
    int countByCategory(Long categoryId);
    int countByTag(String tagName);
    int countSearch(String query, Long categoryId, LocalDateTime from, LocalDateTime to);

    List<Event> latest(int limit);
    List<Event> mostViewed30d(int limit);
    List<Event> similarByTags(Long eventId, int limit);

    void replaceEventTags(Long eventId, List<Long> tagIds);

    boolean updateByAuthor(Event e, long authorId);
    boolean deleteByAuthor(long id, long authorId);

    List<Event> findByAuthor(Long authorId, int limit, int offset);

}
