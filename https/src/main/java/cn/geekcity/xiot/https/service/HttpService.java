package cn.geekcity.xiot.https.service;

import cn.geekcity.xiot.https.service.handler.HttpHandler;
import cn.geekcity.xiot.https.service.impl.HttpServiceImpl;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServerOptions;

import java.util.List;

public interface HttpService {

    static HttpService create(Vertx vertx) {
        return new HttpServiceImpl(vertx, new HttpServerOptions());
    }

    static HttpService create(Vertx vertx, HttpServerOptions options) {
        return new HttpServiceImpl(vertx, options);
    }

    Future<HttpService> start(HttpHandler...handlers);

    Future<HttpService> start(List<HttpHandler> handlers);

    Future<Void> stop();

    int port();

    Vertx vertx();
}
