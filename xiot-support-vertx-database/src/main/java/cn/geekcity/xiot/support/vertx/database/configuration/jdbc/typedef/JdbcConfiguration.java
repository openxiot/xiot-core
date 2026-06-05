package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef;

import io.vertx.core.json.JsonObject;

public abstract class JdbcConfiguration {

    private final JsonObject value;

    public JdbcConfiguration(JsonObject value) {
        this.value = value;
    }

    public JsonObject value() {
        return value;
    }

    abstract public String type();
}
