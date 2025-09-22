package rs.raf.vebdomaci6.repositories.tag;

import rs.raf.vebdomaci6.entities.Tag;

import java.util.List;
import java.util.Optional;

public interface TagRepository {
    List<Tag> findAll();
    Optional<Tag> findById(Long id);
    Optional<Tag> findByName(String name);
    Long create(Tag t);
    boolean delete(Long id);

    List<Tag> listForEvent(Long eventId);
    boolean attachToEvent(Long eventId, Long tagId);
    boolean detachFromEvent(Long eventId, Long tagId);

    Long getOrCreate(String name);
    void replaceEventTags(Long eventId, List<Long> tagIds);
}
