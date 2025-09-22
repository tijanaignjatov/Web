package rs.raf.vebdomaci6.repositories.category;

import rs.raf.vebdomaci6.entities.Category;
import rs.raf.vebdomaci6.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlCategoryRepository extends MySqlAbstractRepository implements CategoryRepository {

    private static String norm(String s){ return s == null ? null : s.trim(); }
    private Category map(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getLong("id"));
        c.setName(rs.getString("name"));
        c.setDescription(rs.getString("description"));
        return c;
    }

    @Override
    public List<Category> findAll() {
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id,name,description FROM categories ORDER BY name")) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Category> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<Category> findAll(int page, int size) {
        int limit = Math.min(Math.max(size, 1), 100);
        int offset = Math.max(0, (Math.max(page,1) - 1) * limit);
        String sql = "SELECT id,name,description FROM categories ORDER BY name LIMIT ? OFFSET ?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                List<Category> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Optional<Category> findById(Long id) {
        String sql = "SELECT id,name,description FROM categories WHERE id=?";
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
    public Optional<Category> findByName(String name) {
        String sql = "SELECT id,name,description FROM categories WHERE name=?";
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
    public Long create(Category c) {
        String nm = norm(c.getName());
        String desc = norm(c.getDescription());
        if (nm == null || nm.isEmpty()) throw new IllegalArgumentException("Category name is required");
        if (desc == null || desc.isEmpty()) throw new IllegalArgumentException("Description is required");
        if (findByName(nm).isPresent()) throw new IllegalArgumentException("Category name already exists");

        String sql = "INSERT INTO categories (name, description) VALUES (?,?)";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nm);
            ps.setString(2, desc);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getLong(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean update(Category c) {
        String nm = norm(c.getName());
        String desc = norm(c.getDescription());
        if (nm == null || nm.isEmpty()) throw new IllegalArgumentException("Category name is required");
        if (desc == null || desc.isEmpty()) throw new IllegalArgumentException("Description is required");

        String existsSql = "SELECT 1 FROM categories WHERE name=? AND id<>? LIMIT 1";
        try (Connection con = newConnection();
             PreparedStatement chk = con.prepareStatement(existsSql)) {
            chk.setString(1, nm);
            chk.setLong(2, c.getId());
            try (ResultSet rs = chk.executeQuery()) {
                if (rs.next()) throw new IllegalArgumentException("Category name already exists");
            }
        } catch (SQLException e) { throw new RuntimeException(e); }

        String sql = "UPDATE categories SET name=?, description=? WHERE id=?";
        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nm);
            ps.setString(2, desc);
            ps.setLong(3, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean deleteIfNoEvents(Long id) {
        final String sql =
                "DELETE FROM categories c " +
                        "WHERE c.id = ? " +
                        "  AND NOT EXISTS (SELECT 1 FROM events e WHERE e.category_id = c.id)";

        try (Connection con = newConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



}
