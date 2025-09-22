package rs.raf.vebdomaci6.services;

import rs.raf.vebdomaci6.entities.Comment;
import rs.raf.vebdomaci6.repositories.comment.CommentRepository;

import javax.inject.Inject;
import java.util.Optional;

public class CommentService {

    private final CommentRepository repo;

    @Inject
    public CommentService(CommentRepository repo) {
        this.repo = repo;
    }

    private static String norm(String s) { return s == null ? null : s.trim(); }

    private void validate(Comment c) {
        if (c == null) throw ServiceException.bad("Nedostaje telo zahteva");
        if (c.getEventId() == null) throw ServiceException.bad("eventId je obavezan");

        c.setAuthorName(norm(c.getAuthorName()));
        c.setText(norm(c.getText()));

        if (c.getAuthorName() == null || c.getAuthorName().isEmpty())
            throw ServiceException.bad("Ime autora je obavezno");
        if (c.getText() == null || c.getText().isEmpty())
            throw ServiceException.bad("Tekst komentara je obavezan");

        if (c.getAuthorName().length() > 100)
            throw ServiceException.bad("Ime autora je predugačko (max 100)");
        if (c.getText().length() > 2000)
            throw ServiceException.bad("Komentar je predugačak (max 2000)");
    }

    public Page<Comment> listForEvent(Long eventId, int page, int limit) {
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");
        int l = Math.max(1, limit);
        int p = Math.max(1, page);
        int offset = (p - 1) * l;
        return new Page<>(repo.findByEvent(eventId, l, offset), p, l);
    }

    public Long add(Comment c) {
        validate(c);
        return repo.create(c);
    }

    public boolean delete(Long id, Long eventId) {
        if (id == null || eventId == null)
            throw ServiceException.bad("id i eventId su obavezni");
        return repo.delete(id, eventId);
    }

    public Optional<Comment> byId(Long id) {
        if (id == null) throw ServiceException.bad("id je obavezan");
        return repo.findById(id);
    }
}
