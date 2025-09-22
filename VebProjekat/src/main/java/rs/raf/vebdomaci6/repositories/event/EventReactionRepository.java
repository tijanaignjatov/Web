package rs.raf.vebdomaci6.repositories.event;


import rs.raf.vebdomaci6.responses.ReactionTotals;

import java.util.List;
import java.util.Optional;

public interface EventReactionRepository {
    boolean upsert(Long eventId, String sid, int value);
    boolean delete(Long eventId, String sid);
    Optional<Integer> getUserReaction(Long eventId, String sid);
    Optional<ReactionTotals> totalsForEvent(Long eventId);
    List<Long> mostReacted(int limit);
}

