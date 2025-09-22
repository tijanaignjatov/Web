package rs.raf.vebdomaci6.repositories.user;

import rs.raf.vebdomaci6.entities.User;
import rs.raf.vebdomaci6.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlUserRepository extends MySqlAbstractRepository implements UserRepository {

    private static String normEmail(String s){
        return s == null ? null : s.trim().toLowerCase();
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("email"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("password_hash"),
                User.Role.valueOf(rs.getString("role")),
                User.Status.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT id,email,first_name,last_name,password_hash,role,status,created_at FROM users WHERE email=?";
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, normEmail(email));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT id,email,first_name,last_name,password_hash,role,status,created_at FROM users WHERE id=?";
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE email=? LIMIT 1";
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, normEmail(email));
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public User insert(User u) {
        String sql = "INSERT INTO users (email,first_name,last_name,password_hash,role,status,created_at) VALUES (?,?,?,?,?,?,NOW())";
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, normEmail(u.getEmail()));
            ps.setString(2, u.getFirstName());
            ps.setString(3, u.getLastName());
            ps.setString(4, u.getPasswordHash());
            ps.setString(5, u.getRole().name());
            ps.setString(6, u.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) u.setId(keys.getLong(1));
            }
            u.setCreatedAt(LocalDateTime.now());
            return u;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public User updateBasic(User u) {
        String sql = "UPDATE users SET email=?, first_name=?, last_name=?, role=?, status=? WHERE id=?";
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, normEmail(u.getEmail()));
            ps.setString(2, u.getFirstName());
            ps.setString(3, u.getLastName());
            ps.setString(4, u.getRole().name());
            ps.setString(5, u.getStatus().name());
            ps.setLong(6, u.getId());
            ps.executeUpdate();
            return u;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean updatePassword(Long id, String passwordHash) {
        String sql = "UPDATE users SET password_hash=? WHERE id=?";
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM users WHERE id=?";
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<User> all() {
        String sql = "SELECT id,email,first_name,last_name,password_hash,role,status,created_at FROM users ORDER BY created_at DESC";
        List<User> list = new ArrayList<>();
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<User> allPaged(int limit, int offset) {
        String sql = "SELECT id,email,first_name,last_name,password_hash,role,status,created_at " +
                "FROM users ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<User> list = new ArrayList<>();
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            ps.setInt(2, Math.max(0, offset));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection c = newConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next(); return rs.getInt(1);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
