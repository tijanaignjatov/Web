package rs.raf.vebdomaci6.repositories.rsvp;

import rs.raf.vebdomaci6.entities.Rsvp;

import java.util.List;
import java.util.Optional;

public interface RsvpRepository {

    Long create(Rsvp r);

    boolean delete(Long id);

    boolean deleteByEventAndUser(Long eventId, Long userId);

    boolean existsForUser(Long eventId, Long userId);

    int countForEvent(Long eventId);

    List<Rsvp> listForEvent(Long eventId, int limit, int offset);

    Optional<Rsvp> findById(Long id);

    boolean deleteByUser(Long eventId, Long userId);


    Optional<Rsvp> findOneByEventAndUser(Long eventId, Long userId);
}
