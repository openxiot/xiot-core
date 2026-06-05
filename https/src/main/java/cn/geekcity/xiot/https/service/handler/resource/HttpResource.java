package cn.geekcity.xiot.https.service.handler.resource;

import cn.geekcity.xiot.https.service.handler.HttpHandler;
import cn.geekcity.xiot.spec.error.HttpError;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;

import java.util.function.BiFunction;

public abstract class HttpResource implements HttpHandler {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass().getSimpleName());

    private final Method[] methods;
    private final String path;

    public enum Method {
        POST,
        DELETE,
        PUT,
        GET
    }

    public HttpResource(String path, Method ...methods) {
        this.methods = methods;
        this.path = path;
    }

    @Override
    public void initialize(Router router) {
        for (Method method : methods) {
            switch (method) {
                case POST:
                    logger.info("=> POST " + path);
                    router.post(path).handler(ctx -> handle(ctx, this::post));
                    break;

                case DELETE:
                    logger.info("=> DELETE " + path);
                    router.delete(path).handler(ctx -> handle(ctx, this::delete));
                    break;

                case PUT:
                    logger.info("=> PUT " + path);
                    router.put(path).handler(ctx -> handle(ctx, this::put));
                    break;

                case GET:
                    logger.info("=> GET " + path);
                    router.get(path).handler(ctx -> handle(ctx, this::get));
                    break;
            }
        }
    }

    private void handle(RoutingContext ctx, BiFunction<HttpServerRequest, Buffer, Future<Buffer>> handler) {
        ctx.request()
                .bodyHandler(body -> handler.apply(ctx.request(), body)
                .onComplete(x -> this.handle(ctx,  x)));
    }

    private void handle(RoutingContext ctx, AsyncResult<Buffer> x) {
        if (x.succeeded()) {
            handle(ctx, x.result());
        } else {
            handle(ctx, x.cause());
        }
    }

    private void handle(RoutingContext ctx, Buffer buffer) {
        JsonObject object = new JsonObject().put("msg", "ok");
        if (buffer != null) {
            object.put("data", buffer.toJson());
        }

        ctx.response().putHeader("Content-Type", "application/json");
        ctx.response().end(object.toBuffer());

        if (buffer == null) {
            logger.info("200 OK");
        } else {
            logger.info(String.format("200 OK %s", object));
        }
    }

    private void handle(RoutingContext ctx, int status, String msg, String description) {
        JsonObject object = new JsonObject().put("msg", msg).put("description", description);

        ctx.response().putHeader("Content-Type", "application/json");
        ctx.response().setStatusCode(status).end(object.toBuffer());

        logger.info(String.format("%d OK %s", status, object));
    }

    public void handle(RoutingContext ctx, Throwable t) {
        if (t instanceof HttpError) {
            HttpError e = (HttpError) t;
            handle(ctx, e.httpStatus(), e.msg(), e.description());
        } else {
            handle(ctx, 503, t.getClass().getSimpleName(), t.toString());
        }
    }

    public Future<Buffer> post(HttpServerRequest request, Buffer body) {
        return Future.failedFuture("POST implemented");
    }

    public Future<Buffer> delete(HttpServerRequest request, Buffer body) {
        return Future.failedFuture("DELETE implemented");
    }

    public Future<Buffer> put(HttpServerRequest request, Buffer body) {
        return Future.failedFuture("PUT not implemented");
    }

    public Future<Buffer> get(HttpServerRequest request, Buffer body) {
        return Future.failedFuture("GET not implemented");
    }
}
