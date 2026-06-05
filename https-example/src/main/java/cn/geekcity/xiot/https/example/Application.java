package cn.geekcity.xiot.https.example;

import cn.geekcity.xiot.https.web.WebService;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

public class Application extends AbstractVerticle {

    private final Logger logger = LoggerFactory.getLogger(this.getClass().getSimpleName());
    private WebService http;

    @Override
    public void start(Promise<Void> promise) {
        http = new MyWebService(vertx);

        http.start()
                .onSuccess(x -> {
                    logger.info("start on: " + x.port());
                    promise.complete();
                })
                .onFailure(e -> {
                    promise.fail("start failed: " + e);
                });
    }

    @Override
    public void stop(Promise<Void> promise) {
        http.stop().onComplete(promise);
    }
}
