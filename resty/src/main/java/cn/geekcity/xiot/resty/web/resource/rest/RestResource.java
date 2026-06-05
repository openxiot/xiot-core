package cn.geekcity.xiot.resty.web.resource.rest;

import io.vertx.core.AsyncResult;

import javax.ws.rs.container.AsyncResponse;
import java.util.UUID;

/**
 * Restful接口资源，可以使用RestResource。
 */
public abstract class RestResource extends RestHandler {

    protected String token(String authorization) {
        if (authorization == null) {
            return null;
        }

        String[] a = authorization.split(" ");
        if (a.length != 2) {
            return null;
        }

        String bearer = a[0];
        if (!"Bearer".equalsIgnoreCase(bearer)) {
            return null;
        }

        return a[1];
    }

    protected <Z> void handle(AsyncResult<Z> x, AsyncResponse ar) {
        handle(getTraceId(), x, ar);
    }

    protected <Z> void handleRedirectResponse(AsyncResult<Z> x, AsyncResponse ar) {
        handleRedirectResponse(getTraceId(), ar, x);
    }

    protected String getTraceId() {
        return getTraceId(null);
    }

    protected String getTraceId(String requestId) {
        if (requestId == null) {
            String[] a = UUID.randomUUID().toString().split("-");
            return a[a.length - 1];
        }

        return requestId;
    }
}
