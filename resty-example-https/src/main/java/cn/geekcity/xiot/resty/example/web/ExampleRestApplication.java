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
import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.Vertx;
import io.vertx.core.http.ClientAuth;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.json.JsonObject;
import io.vertx.core.net.PemKeyCertOptions;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ExampleRestApplication extends RestApplication {

    public ExampleRestApplication() {
        super("example");
    }

    @Override
    protected HttpServerOptions options() {
        return new HttpServerOptions()
                .setIdleTimeout(180)
                .setIdleTimeoutUnit(TimeUnit.SECONDS)
                .setMaxWebSocketFrameSize(1024 * 1024 * 2)
                .setMaxWebSocketMessageSize(1024 * 1024 * 2 * 4)
                .setSsl(true)
                .setPemKeyCertOptions(
                        new PemKeyCertOptions()
                                .setKeyValue(FileInResources.getInstance().getBufferBlocking("/cert/server-key.pem")) // 服务端私钥路径
                                .setCertValue(FileInResources.getInstance().getBufferBlocking("/cert/server-cert.pem")) // 服务端证书路径
                )
                .setClientAuth(ClientAuth.NONE)
                ;
    }

    @Override
    protected Backend backend() {
        return new ExampleBackend();
    }

    @Override
    protected List<Object> resources(Vertx vertx, HttpServer server, JsonObject config) {
        return Arrays.asList(
                new ExampleResource(ExampleService.proxy(vertx)),
                new ExampleUI(),
                new DemoUI(),
                new OpenapiResource(Metadata.class, ExampleResource.class),
                new OpenapiResourceUI("/openapi/ui")
        );
    }
}
