package rs.raf.vebdomaci6.services;

import rs.raf.vebdomaci6.entities.Tag;
import rs.raf.vebdomaci6.repositories.event.EventRepository;
import rs.raf.vebdomaci6.repositories.tag.TagRepository;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TagService {

    private final TagRepository tagRepo;
    private final EventRepository eventRepo;

    @Inject
    public TagService(TagRepository tagRepo, EventRepository eventRepo) {
        this.tagRepo = tagRepo;
        this.eventRepo = eventRepo;
    }

    private static String norm(String s) { return s == null ? null : s.trim(); }

    private static List<String> cleanNames(List<String> in) {
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
        if (in != null) {
            for (String s : in) {
                if (s == null) continue;
                String t = s.trim().toLowerCase();
                if (!t.isEmpty()) set.add(t);
            }
        }
        return new java.util.ArrayList<>(set);
    }

    public List<Tag> listAll() { return tagRepo.findAll(); }

    public Optional<Tag> findOne(Long id) {
        if (id == null) throw ServiceException.bad("ID taga je obavezan");
        return tagRepo.findById(id);
    }

    public Long create(Tag t) {
        if (t == null) throw ServiceException.bad("Nedostaje telo zahteva");
        t.setName(norm(t.getName()));
        if (t.getName() == null || t.getName().isEmpty())
            throw ServiceException.bad("Naziv taga je obavezan");

        t.setName(t.getName().toLowerCase());
        if (tagRepo.findByName(t.getName()).isPresent())
            throw ServiceException.conflict("Tag već postoji");

        return tagRepo.create(t);
    }

    public boolean delete(Long id) {
        if (id == null) throw ServiceException.bad("ID taga je obavezan");
        return tagRepo.delete(id);
    }

    public List<Tag> listForEvent(Long eventId) {
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");
        return tagRepo.listForEvent(eventId);
    }


    public void setTagsForEvent(Long eventId, List<String> tagNames) {
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");

        List<String> cleaned = cleanNames(tagNames);
        List<Long> ids = new ArrayList<Long>();
        for (String name : cleaned) {
            Long id = tagRepo.getOrCreate(name);
            ids.add(id);
        }
        eventRepo.replaceEventTags(eventId, ids);
    }

    public List<String> listTagNamesForEvent(Long eventId) {
        List<Tag> tags = listForEvent(eventId);
        List<String> out = new ArrayList<String>();
        for (Tag t : tags) out.add(t.getName());
        return out;
    }
}
