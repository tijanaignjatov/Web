package rs.raf.vebdomaci6.repositories.event;

import java.util.List;

public interface EventViewRepository {
    boolean addIfNotExists(Long eventId, String sid);
    int countLast30Days(Long eventId);
    List<Long> topViewedLast30Days(int limit);
}

