package rs.raf.vebdomaci6.resources;

import rs.raf.vebdomaci6.entities.Event;
import rs.raf.vebdomaci6.responses.ErrorResponse;
import rs.raf.vebdomaci6.services.ServiceException;
import rs.raf.vebdomaci6.services.ViewService;
import rs.raf.vebdomaci6.services.ReactionService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/views")
@Produces(MediaType.APPLICATION_JSON)
public class ViewResource {

    @Inject private ViewService viewService;
    @Inject private ReactionService reactionService;

    @GET @Path("/top")
    public Response topViewed() {
        try {
            List<Event> items = viewService.top30d(10);
            return Response.ok(items).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @GET @Path("/most-reacted")
    public Response mostReacted() {
        try {
            return Response.ok(reactionService.mostReacted(3)).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @POST @Path("/{eventId}/register")
    public Response register(@PathParam("eventId") Long eventId,
                             @HeaderParam("X-Visitor") String sid) {
        try {
            viewService.trackView(eventId, sid);
            return Response.ok().build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

}
