package cn.geekcity.xiot.resty.example.web;

import cn.geekcity.xiot.resty.backend.Backend;
import cn.geekcity.xiot.resty.example.backend.ExampleBackend;
import cn.geekcity.xiot.resty.example.service.ExampleService;
import cn.geekcity.xiot.resty.example.web.resource.DemoUI;
import cn.geekcity.xiot.resty.example.web.resource.ExampleResource;
import cn.geekcity.xiot.resty.example.web.resource.ExampleUI;
import cn.geekcity.xiot.resty.example.web.resource.Metadata;
import cn.geekcity.xiot.resty.web.RestApplication;
import cn.geekcity.xiot.resty.web.resource.openapi.resources.OpenapiResource;
import cn.geekcity.xiot.resty.web.resource.web.impl.OpenapiResourceUI;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.json.JsonObject;

import java.util.Arrays;
import java.util.List;

public class ExampleRestApplication extends RestApplication {

    public ExampleRestApplication() {
        super("example");
    }

    @Override
    protected HttpServerOptions options() {
        return null;
    }

    @Override
    protected Backend backend() {
        return new ExampleBackend();
    }

    @Override
    protected List<Object> resources(Vertx vertx, HttpServer server, JsonObject config) {
        return Arrays.asList(
                new ExampleResource(vertx, ExampleService.proxy(vertx)),
                new ExampleUI(),
                new DemoUI(),
                new OpenapiResource(Metadata.class, ExampleResource.class),
                new OpenapiResourceUI("/openapi/ui")
        );
    }
}
