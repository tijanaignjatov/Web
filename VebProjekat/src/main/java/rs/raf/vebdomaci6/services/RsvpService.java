package rs.raf.vebdomaci6.services;

import rs.raf.vebdomaci6.entities.Event;
import rs.raf.vebdomaci6.entities.Rsvp;
import rs.raf.vebdomaci6.repositories.event.EventRepository;
import rs.raf.vebdomaci6.repositories.rsvp.RsvpRepository;

import javax.inject.Inject;
import java.util.List;

public class RsvpService {

    private final RsvpRepository repo;
    private final EventRepository eventRepo;

    @Inject
    public RsvpService(RsvpRepository repo, EventRepository eventRepo) {
        this.repo = repo;
        this.eventRepo = eventRepo;
    }

    public Long register(Long eventId, Long userId) {
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");
        if (userId == null)  throw ServiceException.bad("userId je obavezan");

        Event event = eventRepo.findById(eventId)
                .orElseThrow(() -> ServiceException.notFound("Događaj ne postoji"));

        Integer cap = event.getMaxCapacity();
        if (cap != null && cap > 0) {
            int count = repo.countForEvent(eventId);
            if (count >= cap) throw ServiceException.conflict("Nema slobodnih mesta");
        }

        if (repo.existsForUser(eventId, userId)) {
            throw ServiceException.conflict("Već ste prijavljeni na ovaj događaj");
        }

        return repo.create(new Rsvp(eventId, userId));
    }

    public boolean cancel(Long rsvpId) {
        if (rsvpId == null) throw ServiceException.bad("rsvpId je obavezan");
        return repo.delete(rsvpId);
    }

    public boolean cancelMine(Long eventId, Long userId) {
        if (eventId == null || userId == null) return false;
        return repo.deleteByEventAndUser(eventId, userId);
    }

    public boolean isRegistered(Long eventId, Long userId) {
        if (eventId == null || userId == null) return false;
        return repo.existsForUser(eventId, userId);
    }

    public int countForEvent(Long eventId) {
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");
        return repo.countForEvent(eventId);
    }

    public Page<Rsvp> listForEvent(Long eventId, int page, int limit) {
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");
        int p = Math.max(1, page);
        int l = Math.max(1, limit);
        List<Rsvp> items = repo.listForEvent(eventId, l, (p - 1) * l);
        return new Page<>(items, p, l);
    }
}
