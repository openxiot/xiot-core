package cn.geekcity.xiot.resty.example.web;

import cn.geekcity.xiot.resty.example.web.proxy.ExampleServiceHttpProxy;
import cn.geekcity.xiot.support.vertx.database.h2.H2embedded;
import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;

public abstract class AbstractTest {

    private final ExampleRestApplication service = new ExampleRestApplication();
    protected ExampleServiceHttpProxy proxy;

    protected Future<Void> start(Vertx vertx, String file) {
        H2embedded.initialize();

        return deploy(vertx, FileInResources.getInstance().getJsonObjectBlocking(file));
    }

    private Future<Void> deploy(Vertx vertx, JsonObject config) {
        Promise<Void> promise = Promise.promise();

        vertx.deployVerticle(
                service,
                new DeploymentOptions().setConfig(config),
                ar -> {
                    if (ar.succeeded()) {
                        proxy = new ExampleServiceHttpProxy(vertx, service.host(), service.port());
                        promise.complete();
                    } else {
                        promise.fail(ar.cause());
                    }
                });

        return promise.future();
    }
}
