package cn.geekcity.xiot.resty.example;

import cn.geekcity.xiot.resty.example.web.ExampleRestApplication;
import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonObject;

public class Application extends AbstractVerticle {

    @Override
    public void start(Promise<Void> promise) {
        JsonObject cfg = FileInResources.getInstance().getJsonObjectBlocking("/default.json");
        vertx.deployVerticle(new ExampleRestApplication(), new DeploymentOptions().setConfig(cfg))
                .onSuccess(x -> promise.complete())
                .onFailure(promise::fail);
    }

    @Override
    public void stop(Promise<Void> promise) {
        promise.complete();
    }
}
