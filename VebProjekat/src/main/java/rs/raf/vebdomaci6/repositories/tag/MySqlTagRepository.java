package rs.raf.vebdomaci6.repositories.tag;

import rs.raf.vebdomaci6.entities.Tag;
import rs.raf.vebdomaci6.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlTagRepository extends MySqlAbstractRepository implements TagRepository {

    private static String norm(String s){
        return s == null ? null : s.trim().toLowerCase();
    }

    private Tag map(ResultSet rs) throws SQLException {
        Tag t = new Tag();
        t.setId(rs.getLong("id"));
        t.setName(rs.getString("name"));
        return t;
    }

    @Override
    public List<Tag> findAll() {
        String sql = "SELECT id,name FROM tags ORDER BY name";
        List<Tag> out = new ArrayList<>();
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(map(rs));
            return out;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Optional<Tag> findById(Long id) {
        String sql = "SELECT id,name FROM tags WHERE id=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Optional<Tag> findByName(String name) {
        String sql = "SELECT id,name FROM tags WHERE name=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, norm(name));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Long create(Tag t) {
        String nm = norm(t.getName());
        if (nm == null || nm.isEmpty())
            throw new IllegalArgumentException("Tag name is required");

        if (findByName(nm).isPresent())
            throw new IllegalArgumentException("Tag with this name already exists");

        String sql = "INSERT INTO tags (name) VALUES (?)";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nm);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getLong(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean delete(Long id) {
        String delJoin = "DELETE FROM event_tags WHERE tag_id = ?";
        String delTag  = "DELETE FROM tags WHERE id = ?";
        try (Connection con = newConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(delJoin)) {
                ps1.setLong(1, id);
                ps1.executeUpdate();
            }
            int affected;
            try (PreparedStatement ps2 = con.prepareStatement(delTag)) {
                ps2.setLong(1, id);
                affected = ps2.executeUpdate();
            }
            con.commit();
            return affected > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<Tag> listForEvent(Long eventId) {
        String sql = "SELECT t.id,t.name FROM tags t " +
                "JOIN event_tags et ON et.tag_id=t.id " +
                "WHERE et.event_id=? ORDER BY t.name";
        List<Tag> out = new ArrayList<>();
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
            return out;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean attachToEvent(Long eventId, Long tagId) {
        String sql = "INSERT IGNORE INTO event_tags (event_id, tag_id) VALUES (?,?)";
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, tagId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean detachFromEvent(Long eventId, Long tagId) {
        String sql = "DELETE FROM event_tags WHERE event_id=? AND tag_id=?";
        try (Connection con = newConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, tagId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }


    @Override
    public Long getOrCreate(String name) {
        String nm = norm(name);
        if (nm == null || nm.isEmpty())
            throw new IllegalArgumentException("Tag name is required");
        Optional<Tag> ex = findByName(nm);
        if (ex.isPresent()) return ex.get().getId();

        String ins = "INSERT INTO tags(name) VALUES (?)";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nm);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getLong(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void replaceEventTags(Long eventId, List<Long> tagIds) {
        String del = "DELETE FROM event_tags WHERE event_id=?";
        String ins = "INSERT INTO event_tags(event_id, tag_id) VALUES(?,?)";
        try (Connection con = newConnection()) {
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
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
