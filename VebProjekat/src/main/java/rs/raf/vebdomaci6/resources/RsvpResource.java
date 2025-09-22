package rs.raf.vebdomaci6.resources;

import rs.raf.vebdomaci6.responses.ErrorResponse;
import rs.raf.vebdomaci6.services.RsvpService;
import rs.raf.vebdomaci6.services.ServiceException;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Path("/events/{eventId}/rsvps")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RsvpResource {

    @Inject private RsvpService rsvpService;

    @Context
    private ContainerRequestContext reqCtx;

    private Long currentUserId() {
        Object uid = (reqCtx != null) ? reqCtx.getProperty("user_id") : null;
        if (uid == null) throw ServiceException.unauthorized("Potrebna je prijava.");
        try { return Long.parseLong(uid.toString()); }
        catch (NumberFormatException e) { throw ServiceException.unauthorized("Nevažeći korisnik."); }
    }

    private static Response okJson(Map<String, ?> m) { return Response.ok(m).build(); }

    @GET
    @Path("/count")
    public Response count(@PathParam("eventId") Long eventId) {
        try {
            int c = rsvpService.countForEvent(eventId);
            return okJson(Collections.<String,Object>singletonMap("count", c));
        } catch (ServiceException se) {
            return Response.status(se.getStatus())
                    .entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @GET
    @Path("/me")
    public Response me(@PathParam("eventId") Long eventId) {
        try {
            Long userId = currentUserId();
            boolean registered = rsvpService.isRegistered(eventId, userId);
            Map<String,Object> out = new HashMap<String, Object>();
            out.put("registered", registered);
            return okJson(out);
        } catch (ServiceException se) {
            return Response.status(se.getStatus())
                    .entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @POST
    public Response register(@PathParam("eventId") Long eventId) {
        try {
            Long userId = currentUserId();
            Long id = rsvpService.register(eventId, userId);
            Map<String, Object> res = new HashMap<>();
            res.put("id", id);
            res.put("registered", true);
            return Response.status(Response.Status.CREATED).entity(res).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @DELETE
    @Path("/{rsvpId}")
    public Response cancelById(@PathParam("eventId") Long eventId,
                               @PathParam("rsvpId") Long rsvpId) {
        try {
            boolean ok = rsvpService.cancel(rsvpId);
            Map<String, Object> res = new HashMap<>();
            res.put("canceled", ok);
            return okJson(res);

        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @DELETE
    public Response cancelMine(@PathParam("eventId") Long eventId) {
        try {
            Long userId = currentUserId();
            boolean ok = rsvpService.cancelMine(eventId, userId);
            Map<String, Object> res = new HashMap<>();
            res.put("canceled", ok);
            return okJson(res);
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }
}
