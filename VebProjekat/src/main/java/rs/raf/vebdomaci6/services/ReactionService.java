package rs.raf.vebdomaci6.services;

import javax.inject.Inject;

import rs.raf.vebdomaci6.entities.Event;
import rs.raf.vebdomaci6.repositories.comment.CommentReactionRepository;
import rs.raf.vebdomaci6.repositories.event.EventReactionRepository;
import rs.raf.vebdomaci6.repositories.event.EventRepository;
import rs.raf.vebdomaci6.responses.ReactionTotals;

import java.util.ArrayList;
import java.util.List;

public class ReactionService {

    private final EventReactionRepository eventReactions;
    private final CommentReactionRepository commentReactions;
    private final EventRepository eventRepo;

    @Inject
    public ReactionService(EventReactionRepository eventReactions,
                           CommentReactionRepository commentReactions,
                           EventRepository eventRepo) {
        this.eventReactions = eventReactions;
        this.commentReactions = commentReactions;
        this.eventRepo = eventRepo;
    }

    private static String norm(String s) { return s == null ? null : s.trim(); }

    private void validateSidAndValue(String sid, int value){
        String s = norm(sid);
        if (s == null || s.isEmpty()) throw ServiceException.bad("sid je obavezan");
        if (value != 1 && value != -1) throw ServiceException.bad("value mora biti 1 ili -1");
    }

    public void reactEvent(Long eventId, String sid, int value){
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");
        validateSidAndValue(sid, value);
        eventReactions.upsert(eventId, norm(sid), value);
    }

    public void removeEventReaction(Long eventId, String sid){
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");
        String s = norm(sid);
        if (s == null || s.isEmpty()) throw ServiceException.bad("sid je obavezan");
        eventReactions.delete(eventId, s);
    }

    public ReactionTotals eventTotals(Long eventId){
        if (eventId == null) throw ServiceException.bad("eventId je obavezan");
        return eventReactions.totalsForEvent(eventId).orElse(new ReactionTotals(0, 0));
    }

    public void reactComment(Long commentId, String sid, int value){
        if (commentId == null) throw ServiceException.bad("commentId je obavezan");
        validateSidAndValue(sid, value);
        commentReactions.upsert(commentId, norm(sid), value);
    }

    public void removeCommentReaction(Long commentId, String sid){
        if (commentId == null) throw ServiceException.bad("commentId je obavezan");
        String s = norm(sid);
        if (s == null || s.isEmpty()) throw ServiceException.bad("sid je obavezan");
        commentReactions.delete(commentId, s);
    }

    public ReactionTotals commentTotals(Long commentId){
        if (commentId == null) throw ServiceException.bad("commentId je obavezan");
        return commentReactions.totalsForComment(commentId).orElse(new ReactionTotals(0, 0));
    }

    public List<Event> mostReacted(int limit){
        int l = Math.max(1, limit);
        List<Long> ids = eventReactions.mostReacted(l);
        List<Event> out = new ArrayList<>(ids.size());
        for (Long id : ids) {
            eventRepo.findById(id).ifPresent(out::add);
        }
        return out;
    }
}
