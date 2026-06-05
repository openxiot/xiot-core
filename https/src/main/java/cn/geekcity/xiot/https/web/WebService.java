package cn.geekcity.xiot.https.web;

import cn.geekcity.xiot.https.service.HttpService;
import cn.geekcity.xiot.https.service.handler.HttpHandler;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServerOptions;

import java.util.List;

public abstract class WebService {

    private final HttpService service;

    public WebService(Vertx vertx) {
        service = HttpService.create(vertx, options());
    }

    public int port() {
        return service.port();
    }

    public Future<WebService> start() {
        return service.start(resources(service.vertx())).map(x -> this);
    }

    public Future<Void> stop() {
        return service.stop();
    }

    protected abstract HttpServerOptions options();

    protected abstract List<HttpHandler> resources(Vertx vertx);
}
