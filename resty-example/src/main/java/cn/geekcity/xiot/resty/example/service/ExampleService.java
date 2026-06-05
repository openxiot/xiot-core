package cn.geekcity.xiot.resty.example.service;

import cn.geekcity.xiot.resty.example.service.impl.ExampleServiceImpl;
import cn.geekcity.xiot.resty.service.ServiceConstant;
import io.vertx.codegen.annotations.ProxyGen;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

@ProxyGen
public interface ExampleService {

    String NAME = "example";
    String ADDRESS = "service." + NAME;

    static ExampleService create(Vertx vertx) {
        return new ExampleServiceImpl(vertx);
    }

    static ExampleService proxy(Vertx vertx) {
        return createProxy(vertx, ADDRESS);
    }

    static ExampleService createProxy(Vertx vertx, String address) {
        return new ExampleServiceVertxEBProxy(vertx, address, ServiceConstant.OPTIONS_DEFAULT);
    }

    /**
     * 服务状态监测
     * @return 随机数据
     */
    Future<JsonObject> getHealth();

    /**
     * 读取第三方账号平台
     * @return 平台列表
     */
    Future<JsonArray> getPlatforms();
}
