package rs.raf.vebdomaci6.services;

import rs.raf.vebdomaci6.entities.Event;
import rs.raf.vebdomaci6.repositories.event.EventRepository;
import rs.raf.vebdomaci6.repositories.event.EventViewRepository;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

public class ViewService {
    private final EventViewRepository viewRepo;
    private final EventRepository eventRepo;

    @Inject
    public ViewService(EventViewRepository viewRepo, EventRepository eventRepo){
        this.viewRepo = viewRepo;
        this.eventRepo = eventRepo;
    }

    private static String norm(String s) { return s == null ? null : s.trim(); }

    public void trackView(Long eventId, String sid){
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");
        String s = norm(sid);
        if (s == null || s.isEmpty()) throw ServiceException.bad("sid je obavezan");

        boolean inserted = viewRepo.addIfNotExists(eventId, s);
        if (inserted) {
            eventRepo.incrementViews(eventId);
        }
    }

    public List<Event> top30d(int limit){
        int l = Math.max(1, limit);
        List<Long> ids = viewRepo.topViewedLast30Days(l);
        List<Event> out = new ArrayList<>(ids.size());
        for (Long id : ids) {
            eventRepo.findById(id).ifPresent(out::add);
        }
        return out;
    }
}
