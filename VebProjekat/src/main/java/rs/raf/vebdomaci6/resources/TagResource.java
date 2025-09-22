package rs.raf.vebdomaci6.resources;

import rs.raf.vebdomaci6.entities.Tag;
import rs.raf.vebdomaci6.responses.ErrorResponse;
import rs.raf.vebdomaci6.services.ServiceException;
import rs.raf.vebdomaci6.services.TagService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/tags")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TagResource {

    @Inject private TagService tagService;

    @GET
    public Response list(){
        try {
            List<Tag> items = tagService.listAll();
            return Response.ok(items).build();
        } catch (ServiceException se){
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @POST
    public Response create(Tag t){
        try {
            return Response.status(Response.Status.CREATED).entity(tagService.create(t)).build();
        } catch (ServiceException se){
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @DELETE @Path("/{id}")
    public Response delete(@PathParam("id") Long id){
        try {
            return Response.ok(tagService.delete(id)).build();
        } catch (ServiceException se){
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }
}
