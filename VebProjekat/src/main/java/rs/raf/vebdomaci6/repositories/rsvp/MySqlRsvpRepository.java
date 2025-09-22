package rs.raf.vebdomaci6.repositories.rsvp;

import rs.raf.vebdomaci6.entities.Rsvp;
import rs.raf.vebdomaci6.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlRsvpRepository extends MySqlAbstractRepository implements RsvpRepository {


    private Rsvp map(ResultSet rs) throws SQLException {
        Rsvp r = new Rsvp();
        r.setId(rs.getLong("id"));
        r.setEventId(rs.getLong("event_id"));
        Object uid = rs.getObject("user_id");
        r.setUserId(uid == null ? null : rs.getLong("user_id"));
        Timestamp ts = rs.getTimestamp("created_at");
        r.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        return r;
    }


    @Override
    public Long create(Rsvp r) {
        if (r == null || r.getEventId() == null || r.getUserId() == null) {
            throw new IllegalArgumentException("eventId i userId su obavezni za RSVP");
        }

        final String sql =
                "INSERT INTO rsvps (event_id, user_id, created_at) " +
                        "VALUES (?, ?, NOW()) " +
                        "ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id)";

        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, r.getEventId());
            ps.setLong(2, r.getUserId());

            ps.executeUpdate();

            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) return k.getLong(1);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("RSVP create failed", e);
        }
    }

    @Override
    public boolean delete(Long id) {
        final String sql = "DELETE FROM rsvps WHERE id = ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("RSVP delete failed", e);
        }
    }

    @Override
    public boolean deleteByEventAndUser(Long eventId, Long userId) {
        final String sql = "DELETE FROM rsvps WHERE event_id = ? AND user_id = ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("RSVP deleteByEventAndUser failed", e);
        }
    }


    @Override
    public int countForEvent(Long eventId) {
        final String sql = "SELECT COUNT(*) FROM rsvps WHERE event_id = ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("RSVP countForEvent failed", e);
        }
    }

    @Override
    public boolean existsForUser(Long eventId, Long userId) {
        if (userId == null) return false;
        final String sql = "SELECT 1 FROM rsvps WHERE event_id = ? AND user_id = ? LIMIT 1";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("RSVP existsForUser failed", e);
        }
    }

    @Override
    public List<Rsvp> listForEvent(Long eventId, int limit, int offset) {
        final String sql =
                "SELECT id, event_id, user_id, created_at " +
                        "FROM rsvps " +
                        "WHERE event_id = ? " +
                        "ORDER BY created_at DESC " +
                        "LIMIT ? OFFSET ?";
        List<Rsvp> list = new ArrayList<>();
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setInt(2, Math.max(1, limit));
            ps.setInt(3, Math.max(0, offset));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("RSVP listForEvent failed", e);
        }
        return list;
    }

    @Override
    public Optional<Rsvp> findById(Long id) {
        final String sql =
                "SELECT id, event_id, user_id, created_at " +
                        "FROM rsvps WHERE id = ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("RSVP findById failed", e);
        }
    }

    @Override
    public Optional<Rsvp> findOneByEventAndUser(Long eventId, Long userId) {
        final String sql =
                "SELECT id, event_id, user_id, created_at " +
                        "FROM rsvps WHERE event_id = ? AND user_id = ? LIMIT 1";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("RSVP findOneByEventAndUser failed", e);
        }
    }

    @Override
    public boolean deleteByUser(Long eventId, Long userId) {
        String sql = "DELETE FROM rsvps WHERE event_id=? AND user_id=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



}
