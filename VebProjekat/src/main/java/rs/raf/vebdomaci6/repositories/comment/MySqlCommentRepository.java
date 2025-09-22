package rs.raf.vebdomaci6.repositories.comment;

import rs.raf.vebdomaci6.entities.Comment;
import rs.raf.vebdomaci6.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlCommentRepository extends MySqlAbstractRepository implements CommentRepository {

    private Comment map(ResultSet rs) throws SQLException {
        Comment c = new Comment();
        c.setId(rs.getLong("id"));
        c.setEventId(rs.getLong("event_id"));
        c.setAuthorName(rs.getString("author_name"));
        c.setText(rs.getString("text"));
        Timestamp ts = rs.getTimestamp("created_at");
        c.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        c.setLikes(rs.getInt("likes"));
        c.setDislikes(rs.getInt("dislikes"));
        long uid = rs.getLong("user_id");
        c.setUserId(rs.wasNull() ? null : uid);
        return c;
    }

    @Override
    public List<Comment> findByEvent(Long eventId, int limit, int offset) {
        String sql =
                "SELECT id, event_id, author_name, text, created_at, likes, dislikes, user_id " +
                        "FROM comments " +
                        "WHERE event_id=? " +
                        "ORDER BY created_at DESC " +
                        "LIMIT ? OFFSET ?";

        List<Comment> list = new ArrayList<>();
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setInt(2, Math.max(1, limit));
            ps.setInt(3, Math.max(0, offset));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }


    @Override
    public int countByEvent(Long eventId) {
        String sql = "SELECT COUNT(*) FROM comments WHERE event_id=?";
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next(); return rs.getInt(1);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Optional<Comment> findById(Long id) {
        String sql = "SELECT id, event_id, author_name, text, created_at, likes, dislikes, user_id " +
                "FROM comments WHERE id=?";

        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override
    public Long create(Comment c) {
        if (c.getUserId() == null && (c.getAuthorName() == null || c.getAuthorName().trim().isEmpty()))
            throw new IllegalArgumentException("Author name is required for guest comments");

        String sql = "INSERT INTO comments (event_id, author_name, text, user_id) VALUES (?,?,?,?)";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, c.getEventId());
            ps.setString(2, c.getAuthorName());
            ps.setString(3, c.getText());
            if (c.getUserId() == null) ps.setNull(4, Types.BIGINT);
            else ps.setLong(4, c.getUserId());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return null;
    }

    @Override
    public boolean delete(Long id, Long eventId) {
        String sql = "DELETE FROM comments WHERE id=? AND event_id=?";
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, eventId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void deleteByEvent(Long eventId) {
        String sql = "DELETE FROM comments WHERE event_id=?";
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
