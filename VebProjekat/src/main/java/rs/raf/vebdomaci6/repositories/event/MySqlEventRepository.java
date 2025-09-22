package rs.raf.vebdomaci6.repositories.event;

import rs.raf.vebdomaci6.entities.Event;
import rs.raf.vebdomaci6.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlEventRepository extends MySqlAbstractRepository implements EventRepository {

    @Override
    public Optional<Event> findById(Long id) {
        String sql = "SELECT \n" +
                "  e.*, \n" +
                "  u.email AS author_email\n" +
                "FROM events e\n" +
                "JOIN users u ON u.id = e.author_id\n" +
                "WHERE e.id = ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapEvent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Event> findAll(int limit, int offset) {
        String sql = "SELECT id,title,description,created_at,starts_at,location,views_count,max_capacity,author_id,category_id " +
                "FROM events ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<Event> list = new ArrayList<>();
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Math.max(1, limit));
            ps.setInt(2, Math.max(0, offset));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapEvent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Event> findByCategory(Long categoryId, int limit, int offset) {
        String sql = "SELECT id,title,description,created_at,starts_at,location,views_count,max_capacity,author_id,category_id " +
                "FROM events WHERE category_id = ? ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<Event> list = new ArrayList<>();
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, categoryId);
            ps.setInt(2, Math.max(1, limit));
            ps.setInt(3, Math.max(0, offset));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapEvent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


    @Override
    public Event insert(Event e) {
        String sql = "INSERT INTO events (title, description, created_at, starts_at, location, views_count, max_capacity, author_id, category_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = this.newConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, e.getTitle());
            stmt.setString(2, e.getDescription());
            stmt.setTimestamp(3, Timestamp.valueOf(e.getCreatedAt()));
            stmt.setTimestamp(4, Timestamp.valueOf(e.getStartsAt()));
            stmt.setString(5, e.getLocation());
            stmt.setInt(6, e.getViewsCount() == null ? 0 : e.getViewsCount());
            if (e.getMaxCapacity() != null) stmt.setInt(7, e.getMaxCapacity());
            else stmt.setNull(7, Types.INTEGER);
            stmt.setLong(8, e.getAuthorId());
            stmt.setLong(9, e.getCategoryId());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    e.setId(keys.getLong(1));
                }
            }

            return e;
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RuntimeException("SQL error inserting event", ex);
        }
    }

    @Override
    public List<Event> search(String q, Long categoryId, LocalDateTime from, LocalDateTime to, int limit, int offset) {
        StringBuilder sb = new StringBuilder(
                "SELECT id,title,description,created_at,starts_at,location,views_count,max_capacity,author_id,category_id FROM events WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (q != null && !q.isEmpty()) {
            sb.append(" AND (LOWER(title) LIKE ? OR LOWER(description) LIKE ?)");
            String like = "%" + q.toLowerCase().trim() + "%";
            params.add(like); params.add(like);
        }
        if (categoryId != null) {
            sb.append(" AND category_id = ?");
            params.add(categoryId);
        }
        if (from != null) {
            sb.append(" AND starts_at >= ?");
            params.add(Timestamp.valueOf(from));
        }
        if (to != null) {
            sb.append(" AND starts_at <= ?");
            params.add(Timestamp.valueOf(to));
        }
        sb.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?");
        params.add(Math.max(1, limit));
        params.add(Math.max(0, offset));

        List<Event> list = new ArrayList<>();
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sb.toString())) {

            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Timestamp) ps.setTimestamp(i+1, (Timestamp)p);
                else if (p instanceof Long) ps.setLong(i+1, (Long)p);
                else if (p instanceof Integer) ps.setInt(i+1, (Integer)p);
                else ps.setString(i+1, String.valueOf(p));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapEvent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Long create(Event e) {
        String sql = "INSERT INTO events (title,description,starts_at,location,views_count,max_capacity,author_id,category_id) " +
                "VALUES (?,?,?,?,0,?,?,?)";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, e.getTitle());
            ps.setString(2, e.getDescription());
            ps.setTimestamp(3, Timestamp.valueOf(e.getStartsAt()));
            ps.setString(4, e.getLocation());
            if (e.getMaxCapacity() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, e.getMaxCapacity());
            ps.setLong(6, e.getAuthorId());
            ps.setLong(7, e.getCategoryId());

            int rows = ps.executeUpdate();
            if (rows == 0) return null;

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean update(Event e) {
        String sql = "UPDATE events SET title=?, description=?, starts_at=?, location=?, max_capacity=?, category_id=? WHERE id=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getTitle());
            ps.setString(2, e.getDescription());
            ps.setTimestamp(3, Timestamp.valueOf(e.getStartsAt()));
            ps.setString(4, e.getLocation());
            if (e.getMaxCapacity() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, e.getMaxCapacity());
            ps.setLong(6, e.getCategoryId());
            ps.setLong(7, e.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM events WHERE id = ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean incrementViews(Long eventId) {
        final String sql =
                "UPDATE events SET views_count = COALESCE(views_count, 0) + 1 WHERE id = ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean addTag(Long eventId, Long tagId) {
        String sql = "INSERT IGNORE INTO event_tags (event_id, tag_id) VALUES (?, ?)";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, tagId);
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean removeTag(Long eventId, Long tagId) {
        String sql = "DELETE FROM event_tags WHERE event_id = ? AND tag_id = ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, tagId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private Event mapEvent(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getLong("id"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) e.setCreatedAt(created.toLocalDateTime());

        Timestamp starts = rs.getTimestamp("starts_at");
        if (starts != null) e.setStartsAt(starts.toLocalDateTime());

        e.setLocation(rs.getString("location"));
        e.setViewsCount(rs.getInt("views_count"));
        Object mc = rs.getObject("max_capacity");
        e.setMaxCapacity(mc == null ? null : rs.getInt("max_capacity"));
        e.setAuthorId(rs.getLong("author_id"));
        e.setCategoryId(rs.getLong("category_id"));

        if (hasColumn(rs, "author_email")) {
            e.setAuthorEmail(rs.getString("author_email"));
        }
        return e;
    }


    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM events";
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next(); return rs.getInt(1);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public int countByCategory(Long categoryId) {
        String sql = "SELECT COUNT(*) FROM events WHERE category_id=?";
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public int countByTag(String tagName) {
        String sql =
                "SELECT COUNT(*) " +
                        "FROM events e " +
                        "JOIN event_tags et ON et.event_id=e.id " +
                        "JOIN tags t ON t.id=et.tag_id " +
                        "WHERE t.name = ?";
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tagName == null ? null : tagName.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public int countSearch(String q, Long categoryId, LocalDateTime from, LocalDateTime to) {
        StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM events WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (q != null && !q.trim().isEmpty()) {
            sb.append(" AND (LOWER(title) LIKE ? OR LOWER(description) LIKE ?)");
            String like = "%" + q.toLowerCase().trim() + "%";
            params.add(like); params.add(like);
        }
        if (categoryId != null) { sb.append(" AND category_id=?"); params.add(categoryId); }
        if (from != null) { sb.append(" AND starts_at >= ?"); params.add(Timestamp.valueOf(from)); }
        if (to != null)   { sb.append(" AND starts_at <= ?"); params.add(Timestamp.valueOf(to)); }

        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Timestamp) ps.setTimestamp(i+1, (Timestamp)p);
                else if (p instanceof Long) ps.setLong(i+1, (Long)p);
                else ps.setString(i+1, String.valueOf(p));
            }
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }


    @Override
    public List<Event> findByTag(String tagName, int limit, int offset) {
        String sql =
                "SELECT e.id,e.title,e.description,e.created_at,e.starts_at,e.location,e.views_count,e.max_capacity,e.author_id,e.category_id " +
                        "FROM events e " +
                        "JOIN event_tags et ON et.event_id = e.id " +
                        "JOIN tags t ON t.id = et.tag_id " +
                        "WHERE t.name = ? " +
                        "ORDER BY e.created_at DESC LIMIT ? OFFSET ?";

        List<Event> list = new ArrayList<>();
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tagName == null ? null : tagName.trim().toLowerCase());
            ps.setInt(2, Math.max(1, limit));
            ps.setInt(3, Math.max(0, offset));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapEvent(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }


    @Override
    public List<Event> latest(int limit) {
        String sql = "SELECT id,title,description,created_at,starts_at,location,views_count,max_capacity,author_id,category_id " +
                "FROM events ORDER BY created_at DESC LIMIT ?";
        List<Event> list = new ArrayList<>();
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapEvent(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }



    @Override
    public List<Event> mostViewed30d(int limit) {
        String sql =
                "SELECT e.id,e.title,e.description,e.created_at,e.starts_at,e.location,e.views_count,e.max_capacity,e.author_id,e.category_id " +
                        "FROM events e " +
                        "JOIN ( " +
                        "  SELECT event_id, COUNT(*) cnt FROM event_views " +
                        "  WHERE viewed_at >= NOW() - INTERVAL 30 DAY " +
                        "  GROUP BY event_id " +
                        "  ORDER BY cnt DESC " +
                        "  LIMIT ? " +
                        ") v ON v.event_id = e.id";
        List<Event> list = new ArrayList<>();
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapEvent(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }


    @Override
    public List<Event> similarByTags(Long eventId, int limit) {
        String sql =
                "SELECT e2.id,e2.title,e2.description,e2.created_at,e2.starts_at,e2.location,e2.views_count,e2.max_capacity,e2.author_id,e2.category_id " +
                        "FROM event_tags et " +
                        "JOIN event_tags et2 ON et2.tag_id = et.tag_id AND et2.event_id <> et.event_id " +
                        "JOIN events e2 ON e2.id = et2.event_id " +
                        "WHERE et.event_id = ? " +
                        "GROUP BY e2.id " +
                        "ORDER BY COUNT(*) DESC, e2.created_at DESC " +
                        "LIMIT ?";
        List<Event> list = new ArrayList<>();
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setInt(2, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapEvent(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public void replaceEventTags(Long eventId, List<Long> tagIds) {
        String del = "DELETE FROM event_tags WHERE event_id=?";
        String ins = "INSERT INTO event_tags(event_id, tag_id) VALUES(?,?)";
        Connection con = null;
        try {
            con = newConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(del)) {
                ps1.setLong(1, eventId);
                ps1.executeUpdate();
            }
            if (tagIds != null && !tagIds.isEmpty()) {
                try (PreparedStatement ps2 = con.prepareStatement(ins)) {
                    for (Long tagId : tagIds) {
                        ps2.setLong(1, eventId);
                        ps2.setLong(2, tagId);
                        ps2.addBatch();
                    }
                    ps2.executeBatch();
                }
            }
            con.commit();
        } catch (SQLException e) { if (con != null) {
            try { con.rollback(); } catch (SQLException ignore) {}
        }
            throw new RuntimeException(e);
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); } catch (SQLException ignore) {}
                try { con.close(); } catch (SQLException ignore) {}
            }
        }
    }

    private boolean hasColumn(ResultSet rs, String column) {
        try {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            for (int i = 1; i <= cols; i++) {
                if (column.equalsIgnoreCase(md.getColumnLabel(i))) return true;
            }
            return false;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean updateByAuthor(Event e, long authorId) {
        String sql = "UPDATE events SET title=?, description=?, starts_at=?, location=?, max_capacity=?, category_id=? " +
                "WHERE id=? AND author_id=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getTitle());
            ps.setString(2, e.getDescription());
            ps.setTimestamp(3, Timestamp.valueOf(e.getStartsAt()));
            ps.setString(4, e.getLocation());
            if (e.getMaxCapacity() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, e.getMaxCapacity());
            ps.setLong(6, e.getCategoryId());
            ps.setLong(7, e.getId());
            ps.setLong(8, authorId);

            return ps.executeUpdate() > 0; 
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteByAuthor(long id, long authorId) {
        String sql = "DELETE FROM events WHERE id=? AND author_id=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, authorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Event> findByAuthor(Long authorId, int limit, int offset) {
        String sql = "SELECT id,title,description,created_at,starts_at,location,views_count,max_capacity,author_id,category_id " +
                "FROM events WHERE author_id = ? ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<Event> list = new ArrayList<>();
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, authorId);
            ps.setInt(2, Math.max(1, limit));
            ps.setInt(3, Math.max(0, offset));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapEvent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


}
