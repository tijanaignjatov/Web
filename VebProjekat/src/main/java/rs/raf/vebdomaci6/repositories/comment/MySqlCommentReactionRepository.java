package rs.raf.vebdomaci6.repositories.comment;

import rs.raf.vebdomaci6.repositories.MySqlAbstractRepository;
import rs.raf.vebdomaci6.responses.ReactionTotals;

import java.sql.*;
import java.util.Optional;

public class MySqlCommentReactionRepository extends MySqlAbstractRepository implements CommentReactionRepository {

    @Override
    public boolean upsert(Long commentId, String sid, int value) {
        if (value != 1 && value != -1) {
            throw new IllegalArgumentException("Reaction value must be -1 or 1");
        }
        String sql = "INSERT INTO comment_reactions (comment_id, sid, value) VALUES (?,?,?) " +
                "ON DUPLICATE KEY UPDATE value = VALUES(value)";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, commentId);
            ps.setString(2, sid);
            ps.setInt(3, value);
            int affected = ps.executeUpdate();
            return affected == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(Long commentId, String sid) {
        String sql = "DELETE FROM comment_reactions WHERE comment_id=? AND sid=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, commentId);
            ps.setString(2, sid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Integer> getUserReaction(Long commentId, String sid) {
        String sql = "SELECT value FROM comment_reactions WHERE comment_id=? AND sid=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, commentId);
            ps.setString(2, sid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(rs.getInt(1));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<ReactionTotals> totalsForComment(Long commentId) {
        String sql =
                "SELECT " +
                        "  COALESCE(SUM(CASE WHEN value = 1  THEN 1 ELSE 0 END), 0) AS likes, " +
                        "  COALESCE(SUM(CASE WHEN value = -1 THEN 1 ELSE 0 END), 0) AS dislikes " +
                        "FROM comment_reactions WHERE comment_id = ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, commentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new ReactionTotals(
                            rs.getInt("likes"),
                            rs.getInt("dislikes")
                    ));
                }
                return Optional.of(new ReactionTotals(0,0));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void addReaction(Long commentId, String sid, int value) { upsert(commentId, sid, value); }

    public void removeReaction(Long commentId, String sid) { delete(commentId, sid); }

    public Optional<rs.raf.vebdomaci6.entities.CommentReaction> findReaction(Long commentId, String sid) {
        String sql = "SELECT comment_id, sid, value, created_at FROM comment_reactions WHERE comment_id=? AND sid=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, commentId);
            ps.setString(2, sid);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                rs.raf.vebdomaci6.entities.CommentReaction cr =
                        new rs.raf.vebdomaci6.entities.CommentReaction(
                                rs.getLong("comment_id"),
                                rs.getString("sid"),
                                rs.getInt("value"),
                                rs.getTimestamp("created_at").toLocalDateTime()
                        );
                return Optional.of(cr);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int countLikes(Long commentId)  { return countByValue(commentId,  1); }
    public int countDislikes(Long commentId){ return countByValue(commentId, -1); }

    private int countByValue(Long commentId, int value) {
        String sql = "SELECT COUNT(*) FROM comment_reactions WHERE comment_id=? AND value=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, commentId);
            ps.setInt(2, value);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next(); return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
