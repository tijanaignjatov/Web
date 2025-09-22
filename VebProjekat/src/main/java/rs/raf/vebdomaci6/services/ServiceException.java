package rs.raf.vebdomaci6.services;

import rs.raf.vebdomaci6.responses.ErrorResponse;

import javax.ws.rs.core.Response;

public class ServiceException extends RuntimeException {
    private final Response.Status status;

    private ServiceException(Response.Status status, String message) {
        super(message);
        this.status = status;
    }

    public static ServiceException bad(String msg) { return new ServiceException(Response.Status.BAD_REQUEST, msg); }
    public static ServiceException forbidden(String msg) { return new ServiceException(Response.Status.FORBIDDEN, msg); }
    public static ServiceException notFound(String msg) { return new ServiceException(Response.Status.NOT_FOUND, msg); }
    public static ServiceException conflict(String msg) { return new ServiceException(Response.Status.CONFLICT, msg); }
    public static ServiceException unauthorized(String msg){ return new ServiceException(Response.Status.UNAUTHORIZED, msg); }


    public Response.Status getStatus() { return status; }

    public ErrorResponse toErrorResponse(){
        return  new ErrorResponse(this.getMessage());
    }

}
