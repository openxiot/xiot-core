package cn.geekcity.xiot.resty.example.backend;

import cn.geekcity.xiot.resty.backend.Backend;
import cn.geekcity.xiot.resty.example.service.ExampleService;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.MessageConsumer;
import io.vertx.core.json.JsonObject;
import io.vertx.serviceproxy.ServiceBinder;

public class ExampleBackend extends Backend {

    public ExampleBackend() {
        super("example");
    }

    @Override
    protected MessageConsumer<JsonObject> consumer(Vertx vertx, JsonObject config) {
        return new ServiceBinder(vertx)
                .setAddress(ExampleService.ADDRESS)
                .register(
                        ExampleService.class,
                        ExampleService.create(
                                vertx
                        )
                );
    }
}
