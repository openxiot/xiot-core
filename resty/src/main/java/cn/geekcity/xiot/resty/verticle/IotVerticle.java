package cn.geekcity.xiot.resty.verticle;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.json.JsonObject;

public abstract class IotVerticle extends AbstractVerticle {

    private final String name;
    private final String type;

    public IotVerticle(String type, String name) {
        this.type = type;
        this.name = name;
    }

    public String type() {
        return type;
    }

    public String name() {
        return name;
    }

    protected JsonObject getProxyConfig(JsonObject config, String name) {
        JsonObject proxy = config.getJsonObject("proxy", null);
        return proxy.getJsonObject(name, null);
    }

    protected JsonObject getDatabaseConfig(JsonObject config) {
        return config.getJsonObject("database", null);
    }
}
