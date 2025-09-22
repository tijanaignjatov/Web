package rs.raf.vebdomaci6.repositories.event;

import rs.raf.vebdomaci6.repositories.MySqlAbstractRepository;
import rs.raf.vebdomaci6.responses.ReactionTotals;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlEventReactionRepository extends MySqlAbstractRepository implements EventReactionRepository {

    @Override
    public boolean upsert(Long eventId, String sid, int value) {
        if (value != 1 && value != -1) {
            throw new IllegalArgumentException("Reaction value must be -1 or 1");
        }
        String sql = "INSERT INTO event_reactions (event_id, sid, value) VALUES (?,?,?) " +
                "ON DUPLICATE KEY UPDATE value = VALUES(value)";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setString(2, sid);
            ps.setInt(3, value);
            int affected = ps.executeUpdate();
            return affected == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(Long eventId, String sid) {
        String sql = "DELETE FROM event_reactions WHERE event_id=? AND sid=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setString(2, sid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Integer> getUserReaction(Long eventId, String sid) {
        String sql = "SELECT value FROM event_reactions WHERE event_id=? AND sid=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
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
    public Optional<ReactionTotals> totalsForEvent(Long eventId) {
        String sql =
                "SELECT " +
                        "  COALESCE(SUM(CASE WHEN value=1  THEN 1 ELSE 0 END),0) AS likes, " +
                        "  COALESCE(SUM(CASE WHEN value=-1 THEN 1 ELSE 0 END),0) AS dislikes " +
                        "FROM event_reactions WHERE event_id=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ReactionTotals totals = new ReactionTotals(
                            rs.getInt("likes"),
                            rs.getInt("dislikes")
                    );
                    return Optional.of(totals);
                }
                return Optional.of(new ReactionTotals(0, 0));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Long> mostReacted(int limit) {
        String sql =
                "SELECT event_id, COUNT(*) AS cnt " +
                        "FROM event_reactions " +
                        "GROUP BY event_id " +
                        "ORDER BY cnt DESC " +
                        "LIMIT ?";
        List<Long> ids = new ArrayList<>();
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getLong("event_id"));
            }
            return ids;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
