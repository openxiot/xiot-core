package cn.geekcity.xiot.resty.web.resource.rest;

import cn.geekcity.xiot.spec.error.HttpError;
import io.vertx.core.AsyncResult;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.serviceproxy.ServiceException;

import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.core.Response;

public abstract class RestHandler {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass().getSimpleName());

    public void handle(String requestId, AsyncResponse ar, int httpStatus, String msg, String description) {
        JsonObject o = new JsonObject();
        o.put("msg", msg);
        o.put("description", description);
        String content = o.encode();

        Response.Status status = Response.Status.fromStatusCode(httpStatus);
        if (status == null) {
            logger.error("Response.Status.fromStatusCode => null : " + httpStatus);
            status = Response.Status.INTERNAL_SERVER_ERROR;
        }

        ar.resume(Response.status(status).entity(content).build());
        logger.info(String.format("[%s] %d %s %s", requestId, status.getStatusCode(), status.getReasonPhrase(), content));
    }

    private void handle(String traceId, AsyncResponse ar, String msg, Object data) {
        JsonObject object = new JsonObject().put("msg", msg);
        if (data != null) {
            object.put("data", data);
        }

        ar.resume(toResponse(Response.Status.OK, traceId, object.encode()));

        if (data == null) {
            logger.info(String.format("[%s] 200 OK", traceId));
        } else {
            logger.info(String.format("[%s] 200 OK %s", traceId, object));
        }
    }

    public <T> void handle(String requestId, AsyncResult<T> x, AsyncResponse ar) {
        if (x.failed()) {
            handle(requestId, ar, x.cause());
            return;
        }

        if (x.result() == null) {
            handle(requestId, ar, "ok", null);
            return;
        }

        if (x.result() instanceof Void) {
            handle(requestId, ar, "ok", null);
            return;
        }

        if (x.result() instanceof JsonObject) {
            handle(requestId, ar, "ok", x.result());
            return;
        }

        if (x.result() instanceof JsonArray) {
            handle(requestId, ar, "ok", x.result());
            return;
        }

        Response.Status status = Response.Status.INTERNAL_SERVER_ERROR;
        String content = "internal error, invalid result, class.name = " + x.result().getClass().getName();
        ar.resume(toResponse(status, requestId, content));

        logger.info(String.format("[%s] %d %s %s", requestId, status.getStatusCode(), status.getReasonPhrase(), content));
    }

    private Response toResponse(Response.Status status, String requestId, Object content) {
        return Response.status(status).header("requestId", requestId).entity(content).build();
    }

    public <T> void handleRedirectResponse(String requestId, AsyncResponse ar, AsyncResult<T> x) {
        if (x.failed()) {
            handle(requestId, ar, x.cause());
            return;
        }

        if (x.result() == null) {
            handle(requestId, ar, new HttpError(500, "internal error", "ar.result is null"));
            return;
        }

        if (x.result() instanceof Void) {
            handle(requestId, ar, new HttpError(500, "internal error", "ar.result is void"));
            return;
        }

        if (x.result() instanceof JsonObject) {
            JsonObject o = (JsonObject) x.result();
            String location = o.getString("location");
            Response.Status status = Response.Status.FOUND;
            ar.resume(Response.status(status).header("location", location).build());
            logger.info(String.format("[%s] %d %s => %s", requestId, status.getStatusCode(), status.getReasonPhrase(), location));
            return;
        }

        if (x.result() instanceof JsonArray) {
            handle(requestId, ar, new HttpError(500, "internal error", "ar.result is JsonArray" + x.result()));
            return;
        }

        Response.Status status = Response.Status.INTERNAL_SERVER_ERROR;
        String content = "invalid result, class.name = " + x.result().getClass().getName();
        ar.resume(Response.status(status).entity(content).build());
        logger.info(String.format("[%s] %d %s %s", requestId, status.getStatusCode(), status.getReasonPhrase(), content));
    }

    public void handle(String requestId, AsyncResponse ar, Throwable t) {
        if (t instanceof HttpError) {
            HttpError e = (HttpError) t;
            handle(requestId, ar, e.httpStatus(), e.msg(), e.description());
        } else if (t instanceof ServiceException) {
            ServiceException e = (ServiceException) t;
            handle(requestId, ar, e.failureCode(), "error", e.getMessage());
        } else {
            handle(requestId, ar, 503, t.getClass().getSimpleName(), t.toString());
        }
    }
}
