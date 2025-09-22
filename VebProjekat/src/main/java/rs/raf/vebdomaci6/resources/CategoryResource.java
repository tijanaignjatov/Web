package rs.raf.vebdomaci6.resources;

import rs.raf.vebdomaci6.entities.Category;
import rs.raf.vebdomaci6.responses.ErrorResponse;
import rs.raf.vebdomaci6.services.CategoryService;
import rs.raf.vebdomaci6.services.ServiceException;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {

    @Inject
    private CategoryService service;

    @GET
    public Response list() {
        try {
            List<Category> items = service.listAll();
            return Response.ok(items).build();
        } catch (ServiceException se){
            return Response.status(se.getStatus())
                    .entity(new ErrorResponse(se.getMessage()))
                    .build();
        }
    }

    @POST
    public Response create(Category c){
        try {
            Long id = service.create(c);
            Map<String,Object> ok = new HashMap<>();
            ok.put("id", id);
            return Response.status(Response.Status.CREATED).entity(ok).build();
        } catch (ServiceException se){
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @PUT @Path("/{id}")
    public Response update(@PathParam("id") Long id, Category c){
        try {
            c.setId(id);
            service.update(c);
            return Response.ok(c).build();
        } catch (ServiceException se){
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }

    @DELETE @Path("/{id}")
    public Response delete(@PathParam("id") Long id){
        try {
            boolean ok = service.delete(id);
            Map<String,Object> res = new HashMap<>();
            res.put("deleted", ok);
            return Response.ok(res).build();
        } catch (ServiceException se){
            return Response.status(se.getStatus()).entity(new ErrorResponse(se.getMessage())).build();
        }
    }
}
