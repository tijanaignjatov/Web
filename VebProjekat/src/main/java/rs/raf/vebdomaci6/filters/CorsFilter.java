package rs.raf.vebdomaci6.filters;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import javax.ws.rs.Priorities;
import javax.annotation.Priority;
import javax.ws.rs.container.PreMatching;
import java.io.IOException;

@Provider
@PreMatching
@Priority(Priorities.AUTHENTICATION - 1)
public class CorsFilter implements ContainerRequestFilter, ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext req) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            Response.ResponseBuilder rb = Response.ok();
            req.abortWith(rb.build());
        }
    }

    @Override
    public void filter(ContainerRequestContext req, ContainerResponseContext res) throws IOException {
        String origin = req.getHeaderString("Origin");
        if (origin == null || origin.isEmpty()) {
            origin = "*";
        }
        res.getHeaders().putSingle("Access-Control-Allow-Origin", origin);
        res.getHeaders().putSingle("Vary", "Origin");


        res.getHeaders().putSingle("Access-Control-Allow-Credentials", "true");

        res.getHeaders().putSingle(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, PATCH, DELETE, OPTIONS"
        );
        res.getHeaders().putSingle(
                "Access-Control-Allow-Headers",
                "Origin, X-Requested-With, Content-Type, Accept, Authorization, X-Visitor, X-Visitor-Id"
        );
        res.getHeaders().putSingle(
                "Access-Control-Expose-Headers",
                "Content-Type, Authorization"
        );
        res.getHeaders().putSingle("Access-Control-Max-Age", "86400");
    }
}
