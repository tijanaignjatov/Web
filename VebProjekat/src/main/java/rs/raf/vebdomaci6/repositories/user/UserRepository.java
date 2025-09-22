package rs.raf.vebdomaci6.repositories.user;

import rs.raf.vebdomaci6.entities.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
        Optional<User> findByEmail(String email);
        Optional<User> findById(Long id);

        boolean existsByEmail(String email);

        User insert(User u);

        User updateBasic(User u);
        boolean updatePassword(Long id, String passwordHash);

        boolean delete(Long id);

        List<User> all();
        List<User> allPaged(int limit, int offset);
        int countAll();
}
