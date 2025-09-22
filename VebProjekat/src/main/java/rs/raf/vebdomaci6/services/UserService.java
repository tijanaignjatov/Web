package rs.raf.vebdomaci6.services;

import rs.raf.vebdomaci6.entities.User;
import rs.raf.vebdomaci6.repositories.user.UserRepository;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserRepository userRepo;

    @Inject
    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    private static String norm(String s) { return s == null ? null : s.trim(); }

    public List<User> getAll() { return userRepo.all(); }

    public Optional<User> findById(Long id) {
        if (id == null) throw ServiceException.bad("ID korisnika je obavezan");
        return userRepo.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        String e = norm(email);
        if (e == null || e.isEmpty()) throw ServiceException.bad("Email je obavezan");
        return userRepo.findByEmail(e.toLowerCase());
    }

    public User create(User u) {
        if (u == null) throw ServiceException.bad("Nedostaje telo zahteva");

        u.setEmail(norm(u.getEmail()));
        if (u.getEmail() == null || u.getEmail().isEmpty())
            throw ServiceException.bad("Email je obavezan");

        if (userRepo.existsByEmail(u.getEmail()))
            throw ServiceException.conflict("Email je već zauzet");

        if (u.getPasswordHash() == null || u.getPasswordHash().isEmpty())
            throw ServiceException.bad("Lozinka je obavezna");

        if (u.getRole() == null)
            throw ServiceException.bad("Uloga korisnika je obavezna (ADMIN / EVENT_CREATOR)");

        if (u.getStatus() == null) u.setStatus(User.Status.ACTIVE);

        u.setEmail(u.getEmail().toLowerCase());

        return userRepo.insert(u);
    }

    public User update(User u) {
        if (u == null || u.getId() == null)
            throw ServiceException.bad("ID korisnika je obavezan");

        u.setEmail(norm(u.getEmail()));
        if (u.getEmail() == null || u.getEmail().isEmpty())
            throw ServiceException.bad("Email je obavezan");

        userRepo.findByEmail(u.getEmail().toLowerCase()).ifPresent(existing -> {
            if (!existing.getId().equals(u.getId()))
                throw ServiceException.conflict("Email je već zauzet");
        });

        if (u.getRole() == User.Role.ADMIN && u.getStatus() == User.Status.INACTIVE)
            throw ServiceException.forbidden("Admin korisnik ne može biti deaktiviran");

        u.setEmail(u.getEmail().toLowerCase());

        return userRepo.updateBasic(u);
    }

    public boolean delete(Long id) {
        if (id == null) throw ServiceException.bad("ID korisnika je obavezan");
        User u = userRepo.findById(id).orElseThrow(() -> ServiceException.notFound("Korisnik ne postoji"));
        if (u.getRole() == User.Role.ADMIN)
            throw ServiceException.forbidden("Admin korisnik se ne briše");
        return userRepo.delete(id);
    }

    public void activateUser(Long id) {
        if (id == null) throw ServiceException.bad("ID korisnika je obavezan");
        User u = userRepo.findById(id).orElseThrow(() -> ServiceException.notFound("Korisnik ne postoji"));
        u.setStatus(User.Status.ACTIVE);
        userRepo.updateBasic(u);
    }

    public void deactivateUser(Long id) {
        if (id == null) throw ServiceException.bad("ID korisnika je obavezan");
        User u = userRepo.findById(id).orElseThrow(() -> ServiceException.notFound("Korisnik ne postoji"));
        if (u.getRole() == User.Role.ADMIN)
            throw ServiceException.forbidden("Admin korisnik ne može biti deaktiviran");
        u.setStatus(User.Status.INACTIVE);
        userRepo.updateBasic(u);
    }
}
