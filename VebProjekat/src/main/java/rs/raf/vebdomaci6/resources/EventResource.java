package rs.raf.vebdomaci6.resources;

import rs.raf.vebdomaci6.entities.Category;
import rs.raf.vebdomaci6.entities.Event;
import rs.raf.vebdomaci6.responses.ErrorResponse;
import rs.raf.vebdomaci6.responses.ReactionTotals;
import rs.raf.vebdomaci6.services.*;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/events")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EventResource {

    @Inject private EventService eventService;
    @Inject private ReactionService reactionService;
    @Inject private TagService tagService;
    @Inject private CategoryService categoryService;

    @Context
    private ContainerRequestContext reqCtx;

    public EventResource() {}


    @GET
    public Response list(@QueryParam("page")  @DefaultValue("1")  int page,
                         @QueryParam("limit") @DefaultValue("10") int limit) {
        try {
            Page<Event> p = eventService.list(page, limit);
            if (p != null && p.getItems() != null) {
                p.getItems().replaceAll(this::enrich);
            }
            return Response.ok(p).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @GET @Path("/search")
    public Response search(@QueryParam("q") String q,
                           @QueryParam("categoryId") Long categoryId,
                           @QueryParam("from") String from,
                           @QueryParam("to")   String to,
                           @QueryParam("page")  @DefaultValue("1")  int page,
                           @QueryParam("limit") @DefaultValue("10") int limit) {
        try {
            LocalDateTime f = parseDateTime(from);
            LocalDateTime t = parseDateTime(to);
            Page<Event> p = eventService.search(q, categoryId, f, t, page, limit);
            if (p != null && p.getItems() != null) {
                p.getItems().replaceAll(this::enrich);
            }
            return Response.ok(p).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        } catch (DateTimeParseException dtpe) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Neispravan format datuma. Očekivan ISO npr. 2025-09-15T20:30")).build();
        }
    }

    @GET @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        try {
            Event e = eventService.get(id);
            return Response.ok(enrich(e)).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @GET @Path("/category/{categoryId}")
    public Response byCategory(@PathParam("categoryId") Long categoryId,
                               @QueryParam("page")  @DefaultValue("1")  int page,
                               @QueryParam("limit") @DefaultValue("10") int limit) {
        try {
            Page<Event> p = eventService.byCategory(categoryId, page, limit);
            if (p != null && p.getItems() != null) {
                p.getItems().replaceAll(this::enrich);
            }
            return Response.ok(p).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @GET @Path("/tag/{tag}")
    public Response byTag(@PathParam("tag") String tag,
                          @QueryParam("page")  @DefaultValue("1")  int page,
                          @QueryParam("limit") @DefaultValue("10") int limit) {
        try {
            Page<Event> p = eventService.byTag(tag, page, limit);
            if (p != null && p.getItems() != null) {
                p.getItems().replaceAll(this::enrich);
            }
            return Response.ok(p).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @GET @Path("/mine")
    public Response myEvents(@QueryParam("page") @DefaultValue("1") int page,
                             @QueryParam("limit") @DefaultValue("10") int limit) {
        Long uid = readUserIdFromRequest();
        Page<Event> p = eventService.byAuthor(uid, page, limit);
        p.getItems().replaceAll(this::enrich);
        return Response.ok(p).build();
    }


    @POST
    public Response create(Map<String, Object> body) {
        try {
            Long authorId = readUserIdFromRequest();

            Event e = fromBody(body);
            e.setAuthorId(authorId);

            Event created = eventService.create(e);

            List<String> tags = extractTags(body != null ? body.get("tags") : null);
            if (tags != null && !tags.isEmpty()) {
                tagService.setTagsForEvent(created.getId(), tags);
            }

            return Response.status(Response.Status.CREATED).entity(enrich(created)).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Neuspešno kreiranje događaja")).build();
        }
    }

    @PUT @Path("/{id}")
    public Response update(@PathParam("id") Long id, Map<String, Object> body) {
        try {
            assertCanModify(id);
            Event e = fromBody(body);
            e.setId(id);
            eventService.updateAsCurrentUser(e, readUserIdFromRequest(), isAdmin());

            if (body != null && body.containsKey("tags")) {
                List<String> tags = extractTags(body.get("tags"));
                tagService.setTagsForEvent(id, tags);
            }

            return Response.ok(enrich(e)).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Neuspešna izmena događaja")).build();
        }
    }

    @DELETE @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        try {
            assertCanModify(id);
            boolean ok = eventService.deleteAsCurrentUser(id, readUserIdFromRequest(), isAdmin());
            Map<String, Object> res = new HashMap<>();
            res.put("deleted", ok);
            return Response.ok(res).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }


    @POST @Path("/{id}/like")
    public Response like(@PathParam("id") Long eventId,
                         @HeaderParam("X-Visitor") String sid) {
        try {
            reactionService.reactEvent(eventId, sid, +1);
            ReactionTotals t = reactionService.eventTotals(eventId);
            return Response.ok(t).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(se.toErrorResponse()).build();
        }
    }

    @POST @Path("/{id}/dislike")
    public Response dislike(@PathParam("id") Long eventId,
                            @HeaderParam("X-Visitor") String sid) {
        try {
            reactionService.reactEvent(eventId, sid, -1);
            ReactionTotals t = reactionService.eventTotals(eventId);
            return Response.ok(t).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(se.toErrorResponse()).build();
        }
    }

    @GET @Path("/{id}/reactions")
    public Response totals(@PathParam("id") Long eventId) {
        try {
            return Response.ok(reactionService.eventTotals(eventId)).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @DELETE @Path("/{id}/reaction")
    public Response removeReaction(@PathParam("id") Long eventId,
                                   @HeaderParam("X-Visitor") String sid) {
        try {
            reactionService.removeEventReaction(eventId, sid);
            ReactionTotals t = reactionService.eventTotals(eventId);
            return Response.ok(t).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(se.toErrorResponse()).build();
        }
    }


    @GET @Path("/top-reactions")
    public Response mostReacted(@QueryParam("limit") @DefaultValue("3") int limit) {
        try {
            List<Event> list = reactionService.mostReacted(limit);
            for (int i = 0; i < list.size(); i++) list.set(i, enrich(list.get(i)));
            return Response.ok(list).build();
        } catch (ServiceException se) {
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    private Long readUserIdFromRequest() {
        Object uidObj = (reqCtx != null) ? reqCtx.getProperty("user_id") : null;
        if (uidObj == null) throw ServiceException.forbidden("Nedostaje korisnik");
        try { return Long.valueOf(String.valueOf(uidObj)); }
        catch (NumberFormatException nfe) { throw ServiceException.forbidden("Nevažeći korisnik"); }
    }

    private Event enrich(Event e) {
        if (e == null) return null;

        try { e.setTags(tagService.listTagNamesForEvent(e.getId())); } catch (Exception ignore) {}

        try {
            if (e.getCategoryId() != null) {
                Category c = categoryService.findOne(e.getCategoryId()).orElse(null);
                if (c != null) e.setCategoryName(c.getName());
            }
        } catch (Exception ignore) {}

        try {
            ReactionTotals t = reactionService.eventTotals(e.getId());
            e.setLikesCount(t.getLikes());
            e.setDislikesCount(t.getDislikes());
        } catch (Exception ignore) {}

        return e;
    }

    private static Event fromBody(Map<String, Object> body) {
        Event e = new Event();
        if (body == null) return e;

        e.setTitle(      s(body.get("title")));
        e.setDescription(s(body.get("description")));
        e.setLocation(   s(body.get("location")));
        e.setCategoryId( toLong(body.get("categoryId")));
        e.setMaxCapacity(toInt(body.get("maxCapacity")));

        String starts = s(body.get("startsAt"));
        if (starts != null && !starts.isEmpty()) {
            if (starts.length() == 16) starts = starts + ":00";
            e.setStartsAt(LocalDateTime.parse(starts));
        }
        return e;
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    private static List<String> extractTags(Object raw) {
        if (raw == null) return null;

        java.util.List<String> out = new java.util.ArrayList<>();

        if (raw instanceof java.util.List) {
            java.util.List list = (java.util.List) raw;
            for (Object o : list) {
                if (o == null) continue;
                String s = o.toString().trim();
                if (!s.isEmpty()) out.add(s.toLowerCase());
            }
            return out;
        }

        String s = raw.toString();
        String[] parts = s.split("[,;]");
        for (String part : parts) {
            String t = part == null ? null : part.trim();
            if (t != null && !t.isEmpty()) out.add(t.toLowerCase());
        }
        return out;
    }

    private static LocalDateTime parseDateTime(String s) {
        if (s == null || s.isEmpty()) return null;
        return LocalDateTime.parse(s);
    }

    private static String s(Object o) { return o == null ? null : o.toString().trim(); }

    private static Long toLong(Object o) {
        if (o == null) return null;
        if (o instanceof Number) return ((Number) o).longValue();
        String str = o.toString().trim();
        return str.isEmpty() ? null : Long.valueOf(str);
    }

    private static Integer toInt(Object o) {
        if (o == null) return null;
        if (o instanceof Number) return ((Number) o).intValue();
        String str = o.toString().trim();
        return str.isEmpty() ? null : Integer.valueOf(str);
    }

    @GET @Path("/{id}/similar")
    public Response similarByTags(@PathParam("id") Long id, @QueryParam("limit") @DefaultValue("3") int limit) {
        List<Event> items = eventService.similarByTags(id, Math.max(1, Math.min(10, limit)));
        return Response.ok(items).build();
    }

    private boolean isAdmin() {
        Object role = (reqCtx != null) ? reqCtx.getProperty("role") : null;
        return role != null && "ADMIN".equalsIgnoreCase(String.valueOf(role));
    }

    private void assertCanModify(Long eventId) {
        Long uid = readUserIdFromRequest();
        Event existing = eventService.get(eventId);
        if (!uid.equals(existing.getAuthorId()) && !isAdmin()) {
            throw ServiceException.forbidden("Nemaš dozvolu da menjaš/obrišeš ovaj događaj.");
        }
    }

}
