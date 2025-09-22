package rs.raf.vebdomaci6.repositories.category;

import rs.raf.vebdomaci6.entities.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    List<Category> findAll();
    List<Category> findAll(int page, int size);
    Optional<Category> findById(Long id);
    Optional<Category> findByName(String name);
    Long create(Category c);
    boolean update(Category c);
    boolean deleteIfNoEvents(Long id);
}
