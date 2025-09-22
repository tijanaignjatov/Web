package rs.raf.vebdomaci6.services;

import rs.raf.vebdomaci6.entities.Event;
import rs.raf.vebdomaci6.repositories.event.EventRepository;

import javax.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class EventService {

    private final EventRepository repo;

    @Inject
    public EventService(EventRepository repo) {
        this.repo = repo;
    }

    private static String norm(String s) { return s == null ? null : s.trim(); }

    private void validate(Event e, boolean creating) {
        if (e == null) throw ServiceException.bad("Nedostaje telo zahteva");

        e.setTitle(norm(e.getTitle()));
        e.setDescription(norm(e.getDescription()));
        e.setLocation(norm(e.getLocation()));

        if (e.getTitle() == null || e.getTitle().isEmpty())
            throw ServiceException.bad("Naslov je obavezan");
        if (e.getDescription() == null || e.getDescription().isEmpty())
            throw ServiceException.bad("Opis je obavezan");
        if (e.getStartsAt() == null)
            throw ServiceException.bad("Datum održavanja je obavezan");
        if (e.getLocation() == null || e.getLocation().isEmpty())
            throw ServiceException.bad("Lokacija je obavezna");
        if (e.getCategoryId() == null)
            throw ServiceException.bad("Kategorija je obavezna");
        if (e.getMaxCapacity() != null && e.getMaxCapacity() < 0)
            throw ServiceException.bad("Max kapacitet ne može biti negativan");

        if (creating && e.getAuthorId() == null)
            throw ServiceException.bad("Author (creator) je obavezan");
    }

    private void validateRange(LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && from.isAfter(to))
            throw ServiceException.bad("Pogrešan opseg datuma (from > to)");
    }

    public rs.raf.vebdomaci6.services.Page<Event> list(int page, int limit) {
        int l = Math.max(1, limit);
        int p = Math.max(1, page);
        int offset = (p - 1) * l;
        List<Event> items = repo.findAll(l, offset);
        return new rs.raf.vebdomaci6.services.Page<Event>(items, p, l);
    }

    public rs.raf.vebdomaci6.services.Page<Event> search(
            String q, Long categoryId, LocalDateTime from, LocalDateTime to, int page, int limit) {
        validateRange(from, to);
        int l = Math.max(1, limit);
        int p = Math.max(1, page);
        int offset = (p - 1) * l;
        List<Event> items = repo.search(norm(q), categoryId, from, to, l, offset);
        return new rs.raf.vebdomaci6.services.Page<Event>(items, p, l);
    }

    public rs.raf.vebdomaci6.services.Page<Event> byCategory(Long categoryId, int page, int limit) {
        if (categoryId == null) throw ServiceException.bad("categoryId je obavezan");
        int l = Math.max(1, limit);
        int p = Math.max(1, page);
        int offset = (p - 1) * l;
        List<Event> items = repo.findByCategory(categoryId, l, offset);
        return new rs.raf.vebdomaci6.services.Page<Event>(items, p, l);
    }

    public rs.raf.vebdomaci6.services.Page<Event> byTag(String tag, int page, int limit) {
        String t = norm(tag);
        if (t == null || t.isEmpty()) throw ServiceException.bad("tag je obavezan");
        int l = Math.max(1, limit);
        int p = Math.max(1, page);
        int offset = (p - 1) * l;
        List<Event> items = repo.findByTag(t.toLowerCase(), l, offset);
        return new rs.raf.vebdomaci6.services.Page<Event>(items, p, l);
    }

    public Optional<Event> byId(Long id) {
        if (id == null) throw ServiceException.bad("ID je obavezan");
        return repo.findById(id);
    }

    public Event get(Long id) {
        return byId(id).orElseThrow(() -> ServiceException.notFound("Događaj ne postoji"));
    }

    public Event create(Event e) {
        validate(e, true);
        e.setCreatedAt(LocalDateTime.now());
        e.setViewsCount(0);
        return repo.insert(e);
    }


    public boolean update(Event e) {
        if (e.getId() == null) throw ServiceException.bad("ID je obavezan");
        validate(e, false);
        return repo.update(e);
    }

    public boolean delete(Long id) {
        if (id == null) throw ServiceException.bad("ID je obavezan");
        return repo.delete(id);
    }


    public boolean addTag(Long eventId, Long tagId) {
        if (eventId == null || tagId == null) throw ServiceException.bad("eventId i tagId su obavezni");
        return repo.addTag(eventId, tagId);
    }

    public boolean removeTag(Long eventId, Long tagId) {
        if (eventId == null || tagId == null) throw ServiceException.bad("eventId i tagId su obavezni");
        return repo.removeTag(eventId, tagId);
    }

    public List<Event> similarByTags(Long eventId, int limit) {
        if (eventId == null) throw ServiceException.bad("ID događaja je obavezan");
        int lim = Math.max(1, Math.min(10, limit));
        return repo.similarByTags(eventId, lim);
    }

    public boolean updateAsCurrentUser(Event e, Long requesterId, boolean admin) {
        if (e.getId() == null) throw ServiceException.bad("ID je obavezan");
        validate(e, false);
        if (admin) {
            return repo.update(e);
        } else {
            return repo.updateByAuthor(e, requesterId);
        }
    }

    public boolean deleteAsCurrentUser(Long id, Long requesterId, boolean admin) {
        if (id == null) throw ServiceException.bad("ID je obavezan");
        if (admin) {
            return repo.delete(id);
        } else {
            return repo.deleteByAuthor(id, requesterId);
        }
    }

    public Page<Event> byAuthor(Long authorId, int page, int limit) {
        int l = Math.max(1, limit);
        int p = Math.max(1, page);
        int offset = (p - 1) * l;
        List<Event> items = repo.findByAuthor(authorId, l, offset);
        return new Page<>(items, p, l);
    }


}
