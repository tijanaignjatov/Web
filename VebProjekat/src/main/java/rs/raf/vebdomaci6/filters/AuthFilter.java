package rs.raf.vebdomaci6.filters;

import com.auth0.jwt.interfaces.DecodedJWT;
import rs.raf.vebdomaci6.repositories.user.MySqlUserRepository;
import rs.raf.vebdomaci6.services.AuthService;
import rs.raf.vebdomaci6.entities.User;
import rs.raf.vebdomaci6.repositories.user.UserRepository;

import javax.annotation.Priority;
import javax.ws.rs.HttpMethod;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthFilter implements ContainerRequestFilter {

    private static final String AUTH_HEADER   = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final UserRepository userRepo = new MySqlUserRepository();
    private final AuthService authService = new AuthService(userRepo);


    @Override
    public void filter(ContainerRequestContext ctx) throws IOException {
        final String method = ctx.getMethod();

        String path = ctx.getUriInfo().getPath(true);
        if (path.startsWith("/")) path = path.substring(1);
        if (path.startsWith("api/")) path = path.substring(4);

        if (HttpMethod.OPTIONS.equalsIgnoreCase(method)) return;

        if (isPublic(path, method)) return;

        String authHeader = ctx.getHeaderString(AUTH_HEADER);
        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            try {
                String token = authHeader.substring(BEARER_PREFIX.length()).trim();
                DecodedJWT jwt = authService.verify(token);

                Long userIdForCheck = Long.valueOf(jwt.getSubject());
                User u = userRepo.findById(userIdForCheck).orElse(null);
                if (u == null || u.getStatus() != User.Status.ACTIVE) {
                    abort(ctx, Response.Status.FORBIDDEN, "User is deactivated");
                    return;
                }

                Long   userId = userIdForCheck;
                String email  = jwt.getClaim("email").asString();
                String role   = jwt.getClaim("role").asString();

                ctx.setProperty("user_id", userId);
                ctx.setProperty("email",   email);
                ctx.setProperty("role",    role);
                return;
            } catch (Exception e) {
                abort(ctx, Response.Status.UNAUTHORIZED, "Invalid token");
                return;
            }
        }

        abort(ctx, Response.Status.UNAUTHORIZED, "Missing or invalid Authorization header");
    }

    private boolean isPublic(String path, String method) {
        if (HttpMethod.POST.equalsIgnoreCase(method) && "auth/login".equals(path)) return true;

        if (HttpMethod.GET.equalsIgnoreCase(method)) {

            if (path.startsWith("categories")) return true;

            if (path.equals("events")) return true;
            if (path.matches("^events/\\d+$")) return true;
            if (path.equals("events/search")) return true;
            if (path.matches("^events/category/\\d+$")) return true;
            if (path.matches("^events/\\d+/similar$")) return true;
            if (path.startsWith("events/tag/")) return true;

            if (path.matches("^events/\\d+/reactions$")) return true;
            if (path.matches("^events/\\d+/comments/\\d+/reactions$")) return true;

            if (path.equals("views/top")) return true;
            if (path.equals("views/most-reacted")) return true;
            if (path.equals("events/top-reactions")) return true;

        }
        if (HttpMethod.POST.equalsIgnoreCase(method)
                && (path.matches("^events/\\d+/like$") || path.matches("^events/\\d+/dislike$"))) return true;
        if (HttpMethod.DELETE.equalsIgnoreCase(method)
                && path.matches("^events/\\d+/reaction$")) return true;

        if (path.matches("^events/\\d+/comments$")) {
            return HttpMethod.GET.equalsIgnoreCase(method) || HttpMethod.POST.equalsIgnoreCase(method);
        }
        if (HttpMethod.POST.equalsIgnoreCase(method)
                && path.matches("^events/\\d+/comments/\\d+/(like|dislike)$")) return true;
        if (HttpMethod.DELETE.equalsIgnoreCase(method)
                && path.matches("^events/\\d+/comments/\\d+/reaction$")) return true;


        if (HttpMethod.POST.equalsIgnoreCase(method)
                && path.matches("^views/\\d+/register$")) return true;

        if (HttpMethod.GET.equalsIgnoreCase(method) && path.matches("^events/\\d+/rsvps/count$")) return true;

        return false;
    }

    private void abort(ContainerRequestContext ctx, Response.Status status, String message) {
        Map<String, String> err = new HashMap<>();
        err.put("error", message);
        ctx.abortWith(Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(err)
                .build());
    }
}
