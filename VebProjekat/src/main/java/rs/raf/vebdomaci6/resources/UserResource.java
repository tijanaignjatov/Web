package rs.raf.vebdomaci6.resources;

import com.auth0.jwt.interfaces.DecodedJWT;
import rs.raf.vebdomaci6.entities.User;
import rs.raf.vebdomaci6.repositories.user.MySqlUserRepository;
import rs.raf.vebdomaci6.repositories.user.UserRepository;
import rs.raf.vebdomaci6.responses.ErrorResponse;
import rs.raf.vebdomaci6.services.AuthService;
import rs.raf.vebdomaci6.services.ServiceException;
import rs.raf.vebdomaci6.services.UserService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.*;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    private final UserRepository userRepo = new MySqlUserRepository();
    private final AuthService authService = new AuthService(userRepo);
    private final UserService userService = new UserService(userRepo);

    @POST
    @Path("/login")
    public Response login(Map<String, String> body) {
        try {
            String email = body.get("email");
            String password = body.get("password");

            User u = authService.login(email, password);
            String token = authService.issueJwt(u);

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("id", u.getId());
            response.put("email", u.getEmail());
            response.put("role", u.getRole());
            response.put("firstName", u.getFirstName());
            response.put("lastName",  u.getLastName());

            return Response.ok(response).build();

        } catch (ServiceException se) {
            Map<String, String> err = new HashMap<>();
            err.put("error", se.getMessage());
            return Response.status(se.getStatus()).entity(err).build();
        }
    }

    @GET
    @Path("/me")
    public Response me(@HeaderParam("Authorization") String authHeader) {
        try {
            DecodedJWT jwt = authService.verify(authHeader);
            Long userId = Long.valueOf(jwt.getSubject());

            String first = jwt.getClaim("firstName").asString();
            String last  = jwt.getClaim("lastName").asString();

            if (first == null || last == null) {
                User u = userRepo.findById(userId)
                        .orElseThrow(() -> ServiceException.notFound("User not found"));
                if (first == null) first = u.getFirstName();
                if (last  == null) last  = u.getLastName();
            }

            Map<String, Object> ok = new HashMap<>();
            ok.put("id", userId);
            ok.put("email", jwt.getClaim("email").asString());
            ok.put("role", jwt.getClaim("role").asString());
            ok.put("firstName", first);
            ok.put("lastName",  last);
            return Response.ok(ok).build();
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("error", "Invalid token");
            return Response.status(Response.Status.UNAUTHORIZED).entity(err).build();
        }
    }

    @POST @Path("/register")
    public Response register(Map<String, String> body) {
        try {
            String email     = body.get("email");
            String firstName = body.getOrDefault("firstName", "");
            String lastName  = body.getOrDefault("lastName", "");
            String password  = body.get("password");
            String role      = body.getOrDefault("role", "EVENT_CREATOR");

            User u = authService.register(email, firstName, lastName, password, role);

            Map<String, Object> ok = new HashMap<>();
            ok.put("id", u.getId());
            ok.put("email", u.getEmail());
            ok.put("role", u.getRole());
            ok.put("status", u.getStatus());
            return Response.ok(ok).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus())
                    .entity(new ErrorResponse(se.getMessage()))
                    .build();
        }
    }


    private void requireAdmin(@HeaderParam("Authorization") String authHeader) {
        DecodedJWT jwt = authService.verify(authHeader);
        String role = jwt.getClaim("role").asString();
        if (!"ADMIN".equals(role)) throw ServiceException.forbidden("Potrebna je ADMIN uloga");
    }

    @GET
    public Response list(@HeaderParam("Authorization") String authHeader,
                         @QueryParam("page")  @DefaultValue("1")  int page,
                         @QueryParam("limit") @DefaultValue("50") int limit) {
        try {
            requireAdmin(authHeader);

            List<User> all = userService.getAll();
            if (all == null) all = new ArrayList<>();

            int p = Math.max(page, 1);
            int l = Math.max(limit, 1);
            int from = Math.min((p - 1) * l, all.size());
            int to   = Math.min(from + l, all.size());

            Map<String, Object> out = new HashMap<>();
            out.put("items", all.subList(from, to));
            out.put("page", p);
            out.put("limit", l);
            out.put("total", all.size());
            out.put("pages", (int)Math.max(1, Math.ceil(all.size() / (double) l)));
            return Response.ok(out).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus())
                    .entity(new ErrorResponse(se.getMessage()))
                    .build();
        }
    }

    @POST
    public Response create(@HeaderParam("Authorization") String authHeader,
                           Map<String, Object> body) {
        try {
            requireAdmin(authHeader);
            if (body == null) throw ServiceException.bad("Nedostaje telo");

            String firstName = s(body.get("firstName"));
            String lastName  = s(body.get("lastName"));
            String email     = s(body.get("email"));
            String roleStr   = s(body.get("role"));
            String password  = s(body.get("password"));

            if (firstName == null || firstName.isEmpty()) throw ServiceException.bad("Ime je obavezno");
            if (lastName  == null || lastName.isEmpty())  throw ServiceException.bad("Prezime je obavezno");
            if (email     == null || email.isEmpty())     throw ServiceException.bad("Email je obavezan");
            if (password  == null || password.isEmpty())  throw ServiceException.bad("Lozinka je obavezna");

            User.Role role;
            try { role = User.Role.valueOf(roleStr != null ? roleStr : "EVENT_CREATOR"); }
            catch (Exception ignore) { role = User.Role.EVENT_CREATOR; }

            String hash = authService.hashPassword(password);

            User u = new User();
            u.setFirstName(firstName);
            u.setLastName(lastName);
            u.setEmail(email.toLowerCase());
            u.setRole(role);
            u.setStatus(User.Status.ACTIVE);
            u.setPasswordHash(hash);

            User created = userService.create(u);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus())
                    .entity(new ErrorResponse(se.getMessage()))
                    .build();
        }
    }

    @POST @Path("/{id}/activate")
    public Response activate(@HeaderParam("Authorization") String authHeader,
                             @PathParam("id") Long id) {
        try {
            requireAdmin(authHeader);
            userService.activateUser(id);
            return Response.ok(Collections.singletonMap("ok", Boolean.TRUE)).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus())
                    .entity(new ErrorResponse(se.getMessage()))
                    .build();
        }
    }

    @POST @Path("/{id}/deactivate")
    public Response deactivate(@HeaderParam("Authorization") String authHeader,
                               @PathParam("id") Long id) {
        try {
            requireAdmin(authHeader);
            userService.deactivateUser(id);
            return Response.ok(Collections.singletonMap("ok", Boolean.TRUE)).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus())
                    .entity(new ErrorResponse(se.getMessage()))
                    .build();
        }
    }

    private static String s(Object o) { return o == null ? null : o.toString().trim(); }
}
