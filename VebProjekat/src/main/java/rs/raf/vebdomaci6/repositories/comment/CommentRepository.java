package rs.raf.vebdomaci6.repositories.comment;

import rs.raf.vebdomaci6.entities.Comment;
import java.util.List;
import java.util.Optional;

public interface CommentRepository {
    List<Comment> findByEvent(Long eventId, int limit, int offset);
    int countByEvent(Long eventId);
    Optional<Comment> findById(Long id);
    Long create(Comment c);
    boolean delete(Long id, Long eventId);
    void deleteByEvent(Long eventId);
}
