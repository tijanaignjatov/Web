package rs.raf.vebdomaci6.resources;

import rs.raf.vebdomaci6.entities.Comment;
import rs.raf.vebdomaci6.responses.ErrorResponse;
import rs.raf.vebdomaci6.responses.ReactionTotals;
import rs.raf.vebdomaci6.services.CommentService;
import rs.raf.vebdomaci6.services.Page;
import rs.raf.vebdomaci6.services.ReactionService;
import rs.raf.vebdomaci6.services.ServiceException;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/events/{eventId}/comments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CommentResource {

    @Inject private CommentService commentService;
    @Inject private ReactionService reactionService;

    @GET
    public Response list(@PathParam("eventId") Long eventId,
                         @QueryParam("page")  @DefaultValue("1")  int page,
                         @QueryParam("limit") @DefaultValue("10") int limit) {
        try {
            Page<Comment> p = commentService.listForEvent(eventId, page, limit);
            if (p != null && p.getItems() != null) {
                p.getItems().forEach(this::enrich);
            }
            return Response.ok(p).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @POST
    public Response create(@PathParam("eventId") Long eventId, Comment c) {
        try {
            c.setEventId(eventId);
            Long id = commentService.add(c);

            Map<String, Object> res = new HashMap<>();
            res.put("id", id);
            return Response.status(Response.Status.CREATED).entity(res).build();


        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @DELETE
    @Path("/{commentId}")
    public Response delete(@PathParam("eventId") Long eventId,
                           @PathParam("commentId") Long commentId) {
        try {
            boolean ok = commentService.delete(commentId, eventId);
            Map<String, Object> res = new HashMap<>();
            res.put("deleted", ok);
            return Response.ok(res).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @POST @Path("/{commentId}/like")
    public Response likeComment(@PathParam("commentId") Long commentId,
                                @HeaderParam("X-Visitor") String sid) {
        try {
            reactionService.reactComment(commentId, sid, +1);
            ReactionTotals t = reactionService.commentTotals(commentId);
            return Response.ok(t).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(se.toErrorResponse()).build();
        }
    }

    @POST @Path("/{commentId}/dislike")
    public Response dislikeComment(@PathParam("commentId") Long commentId,
                                   @HeaderParam("X-Visitor") String sid) {
        try {
            reactionService.reactComment(commentId, sid, -1);
            ReactionTotals t = reactionService.commentTotals(commentId);
            return Response.ok(t).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(se.toErrorResponse()).build();
        }
    }

    @DELETE @Path("/{commentId}/reaction")
    public Response removeCommentReaction(@PathParam("commentId") Long commentId,
                                          @HeaderParam("X-Visitor") String sid) {
        try {
            reactionService.removeCommentReaction(commentId, sid);
            ReactionTotals t = reactionService.commentTotals(commentId);
            return Response.ok(t).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(se.toErrorResponse()).build();
        }
    }

    @GET @Path("/{commentId}/reactions")
    public Response commentReactions(@PathParam("commentId") Long commentId) {
        try {
            ReactionTotals t = reactionService.commentTotals(commentId);
            return Response.ok(t).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    private void enrich(Comment c) {
        try {
            ReactionTotals t = reactionService.commentTotals(c.getId());
            c.setLikesCount(t.getLikes());
            c.setDislikesCount(t.getDislikes());
        } catch (Exception ignore) {

        }
    }
}
