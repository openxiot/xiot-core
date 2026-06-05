package cn.geekcity.xiot.resty.example.service.impl;

import cn.geekcity.xiot.resty.example.service.ExampleService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.serviceproxy.ServiceException;

public class ExampleServiceImpl implements ExampleService {

    private static final String TAG = ExampleServiceImpl.class.getSimpleName();
    private final Logger logger = LoggerFactory.getLogger(TAG);
    private final Vertx vertx;

    public ExampleServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public Future<JsonObject> getHealth() {
        logger.info("getHealth");
        return Future.succeededFuture(new JsonObject().put("hello", "ExampleService!"));
    }

    @Override
    public Future<JsonArray> getPlatforms() {
        logger.info("getPlatforms");
//        return Future.failedFuture(new ServiceException(200, "内部错误哈"));
        return Future.succeededFuture(new JsonArray());
    }
}
