package cn.geekcity.xiot.resty.backend;

import cn.geekcity.xiot.resty.verticle.IotVerticle;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.MessageConsumer;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;

public abstract class Backend extends IotVerticle {

    private final String TAG = this.getClass().getSimpleName();
    private final Logger logger = LoggerFactory.getLogger(TAG);
    private MessageConsumer<JsonObject> consumer;

    public Backend(String name) {
        super("backend", name);
    }

    private void startService(Vertx vertx, JsonObject config) {
        consumer = consumer(vertx, config);
    }

    private void stopService() {
        consumer.unregister();
    }

    @Override
    public void start(Promise<Void> promise) {
        logger.info("start: " + config());

        startService(vertx, config());

        promise.complete();
    }

    @Override
    public void stop(Promise<Void> promise) {
        logger.info( "stop");

        stopService();

        promise.complete();
    }

    protected abstract MessageConsumer<JsonObject> consumer(Vertx vertx, JsonObject config);
}
