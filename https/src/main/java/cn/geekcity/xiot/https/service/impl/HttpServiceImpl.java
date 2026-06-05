package cn.geekcity.xiot.https.service.impl;

import cn.geekcity.xiot.https.service.handler.HttpHandler;
import cn.geekcity.xiot.https.service.HttpService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.ext.web.Router;

import java.util.Arrays;
import java.util.List;

public class HttpServiceImpl implements HttpService {

    private final Vertx vertx;
    private final HttpServer server;

    public HttpServiceImpl(Vertx vertx, HttpServerOptions options) {
        this.vertx = vertx;
        this.server = vertx.createHttpServer(options == null ? new HttpServerOptions() : options);
    }

    @Override
    public Future<HttpService> start(HttpHandler...handlers) {
        return start(Arrays.asList(handlers));
    }

    @Override
    public Future<HttpService> start(List<HttpHandler> handlers) {
        Router router = Router.router(vertx);

        for (HttpHandler handler : handlers) {
            handler.initialize(router);
        }

        return server.requestHandler(router)
                .listen().map(x -> this);
    }

    @Override
    public int port() {
        return this.server.actualPort();
    }

    @Override
    public Vertx vertx() {
        return vertx;
    }

    @Override
    public Future<Void> stop() {
        return server.close();
    }
}
