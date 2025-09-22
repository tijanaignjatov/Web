package rs.raf.vebdomaci6.resources;

import com.auth0.jwt.interfaces.DecodedJWT;
import rs.raf.vebdomaci6.entities.User;
import rs.raf.vebdomaci6.repositories.user.MySqlUserRepository;
import rs.raf.vebdomaci6.repositories.user.UserRepository;
import rs.raf.vebdomaci6.requests.LoginRequest;
import rs.raf.vebdomaci6.responses.LoginResponse;
import rs.raf.vebdomaci6.services.AuthService;
import rs.raf.vebdomaci6.services.ServiceException;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    private final UserRepository userRepo = new MySqlUserRepository();
    private final AuthService authService = new AuthService(userRepo);

    @POST
    @Path("/login")
    public Response login(LoginRequest req) {
        try {
            User u = authService.login(req.getEmail(), req.getPassword());
            String jwt = authService.issueJwt(u);

            LoginResponse payload = new LoginResponse(
                    jwt,
                    u.getId(),
                    u.getEmail(),
                    u.getRole() == null ? null : u.getRole().name()
            );
            return Response.ok(payload).build();

        } catch (ServiceException se) {
            Map<String, String> err = new HashMap<String, String>();
            err.put("error", se.getMessage());
            return Response.status(se.getStatus()).entity(err).build();
        }
    }

    @POST
    @Path("/register")
    public Response register(Map<String, String> body) {
        try {
            String email = body.get("email");
            String first = body.containsKey("firstName") ? body.get("firstName") : "";
            String last  = body.containsKey("lastName")  ? body.get("lastName")  : "";
            String pass  = body.get("password");
            String role  = body.containsKey("role") ? body.get("role") : "EVENT_CREATOR";

            User u = authService.register(email, first, last, pass, role);

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("id", u.getId());
            res.put("email", u.getEmail());
            res.put("role", u.getRole() == null ? null : u.getRole().name());
            res.put("firstName", u.getFirstName());
            res.put("lastName", u.getLastName());
            return Response.status(Response.Status.CREATED).entity(res).build();

        } catch (ServiceException se) {
            Map<String, String> err = new HashMap<String, String>();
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
            Optional<User> opt = userRepo.findById(userId);

            if (!opt.isPresent()) {
                Map<String, String> err = new HashMap<String, String>();
                err.put("error", "User not found");
                return Response.status(Response.Status.UNAUTHORIZED).entity(err).build();
            }

            User u = opt.get();

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("id", u.getId());
            res.put("email", u.getEmail());
            res.put("role", u.getRole() == null ? null : u.getRole().name());
            res.put("firstName", u.getFirstName());
            res.put("lastName", u.getLastName());
            return Response.ok(res).build();

        } catch (Exception e) {
            Map<String, String> err = new HashMap<String, String>();
            err.put("error", "Invalid token");
            return Response.status(Response.Status.UNAUTHORIZED).entity(err).build();
        }
    }
}
