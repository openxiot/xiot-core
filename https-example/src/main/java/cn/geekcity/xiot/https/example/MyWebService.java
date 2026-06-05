package cn.geekcity.xiot.https.example;

import cn.geekcity.xiot.https.example.resource.Hello2;
import cn.geekcity.xiot.https.web.WebService;
import cn.geekcity.xiot.https.example.resource.Hello;
import cn.geekcity.xiot.https.service.handler.HttpHandler;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServerOptions;

import java.util.ArrayList;
import java.util.List;

public class MyWebService extends WebService {

    public MyWebService(Vertx vertx) {
        super(vertx);
    }

    @Override
    protected HttpServerOptions options() {
        return null;
    }

    @Override
    protected List<HttpHandler> resources(Vertx vertx) {
        List<HttpHandler> handlers = new ArrayList<>();

        handlers.add(new Hello());
        handlers.add(new Hello2());

        return handlers;
    }
}
