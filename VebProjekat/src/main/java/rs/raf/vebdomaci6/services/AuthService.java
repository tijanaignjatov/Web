package rs.raf.vebdomaci6.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.apache.commons.codec.digest.DigestUtils;
import rs.raf.vebdomaci6.entities.User;
import rs.raf.vebdomaci6.repositories.user.UserRepository;

import java.util.Date;

public class AuthService {

    private static final String JWT_SECRET = "secret123";
    private static final long   EXP_MS     = 1000L * 60 * 60 * 8;

    private final UserRepository userRepo;
    private final Algorithm alg = Algorithm.HMAC256(JWT_SECRET);

    public AuthService(UserRepository userRepo) { this.userRepo = userRepo; }

    private static String norm(String s) { return s == null ? null : s.trim(); }

    public String hashPassword(String passwordPlain) {
        String p = norm(passwordPlain);
        if (p == null || p.isEmpty())
            throw ServiceException.bad("Lozinka je obavezna");
        return DigestUtils.sha256Hex(p);
    }

    private static String cleanupBearer(String header) {
        if (header == null) return "";
        String pfx = "Bearer ";
        return header.startsWith(pfx) ? header.substring(pfx.length()) : header;
    }

    public User login(String email, String passwordPlain) {
        String em = norm(email);
        String pw = norm(passwordPlain);
        if (em == null || em.isEmpty() || pw == null || pw.isEmpty())
            throw ServiceException.bad("Email i lozinka su obavezni");

        User u = userRepo.findByEmail(em.toLowerCase())
                .orElseThrow(() -> ServiceException.forbidden("Pogrešan email ili lozinka"));

        if (!u.isActive())
            throw ServiceException.forbidden("Nalog nije aktivan");

        String hash = hashPassword(pw);
        if (!hash.equalsIgnoreCase(u.getPasswordHash()))
            throw ServiceException.forbidden("Pogrešan email ili lozinka");

        return u;
    }

    public String issueJwt(User u) {
        long now = System.currentTimeMillis();
        return JWT.create()
                .withSubject(String.valueOf(u.getId()))
                .withClaim("email", u.getEmail())
                .withClaim("firstName", u.getFirstName())
                .withClaim("lastName", u.getLastName())
                .withClaim("role", u.getRole() == null ? null : u.getRole().name())
                .withIssuedAt(new Date(now))
                .withExpiresAt(new Date(now + EXP_MS))
                .sign(alg);
    }

    public DecodedJWT verify(String tokenOrBearerHeader) {
        String token = cleanupBearer(tokenOrBearerHeader);
        return JWT.require(alg).build().verify(token);
    }

    public User register(String email, String firstName, String lastName,
                         String passwordPlain, String roleStr) {
        String em = norm(email);
        if (em == null || em.isEmpty()) throw ServiceException.bad("Email je obavezan");
        String pw = norm(passwordPlain);
        if (pw == null || pw.isEmpty()) throw ServiceException.bad("Lozinka je obavezna");

        if (userRepo.findByEmail(em.toLowerCase()).isPresent())
            throw ServiceException.conflict("Email je zauzet");

        User u = new User();
        u.setEmail(em.toLowerCase());
        u.setFirstName(firstName == null ? "" : firstName.trim());
        u.setLastName(lastName == null ? "" : lastName.trim());
        u.setPasswordHash(hashPassword(pw));

        User.Role role = User.Role.EVENT_CREATOR;
        if (roleStr != null && !roleStr.trim().isEmpty()) {
            try { role = User.Role.valueOf(roleStr.trim().toUpperCase()); }
            catch (IllegalArgumentException ignore) {}
        }
        u.setRole(role);
        u.setStatus(User.Status.ACTIVE);

        return userRepo.insert(u);
    }
}
