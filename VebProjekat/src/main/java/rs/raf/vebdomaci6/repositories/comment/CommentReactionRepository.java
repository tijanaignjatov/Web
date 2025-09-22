package rs.raf.vebdomaci6.repositories.comment;

import rs.raf.vebdomaci6.responses.ReactionTotals;

import java.util.Optional;

public interface CommentReactionRepository {
    boolean upsert(Long commentId, String sid, int value);
    boolean delete(Long commentId, String sid);
    Optional<Integer> getUserReaction(Long commentId, String sid);
    Optional<ReactionTotals> totalsForComment(Long commentId);
}
