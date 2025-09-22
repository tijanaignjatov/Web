package rs.raf.vebdomaci6.repositories.event;

import rs.raf.vebdomaci6.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlEventViewRepository extends MySqlAbstractRepository implements EventViewRepository {

    @Override
    public boolean addIfNotExists(Long eventId, String sid) {
        String sql = "INSERT IGNORE INTO event_views (event_id, sid) VALUES (?, ?)";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setString(2, sid);
            int affected = ps.executeUpdate();
            return affected == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int countLast30Days(Long eventId) {
        String sql = "SELECT COUNT(*) FROM event_views " +
                "WHERE event_id=? AND viewed_at >= NOW() - INTERVAL 30 DAY";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Long> topViewedLast30Days(int limit) {
        String sql =
                "SELECT event_id " +
                        "FROM event_views " +
                        "WHERE viewed_at >= NOW() - INTERVAL 30 DAY " +
                        "GROUP BY event_id " +
                        "ORDER BY COUNT(*) DESC " +
                        "LIMIT ?";
        List<Long> out = new ArrayList<>();
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(rs.getLong(1));
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
