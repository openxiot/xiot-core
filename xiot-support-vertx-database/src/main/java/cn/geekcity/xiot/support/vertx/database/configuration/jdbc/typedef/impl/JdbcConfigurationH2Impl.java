package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.JdbcConfiguration;
import io.vertx.core.json.JsonObject;

public class JdbcConfigurationH2Impl extends JdbcConfiguration {

    private final String mode;

    public JdbcConfigurationH2Impl(JsonObject o, String mode) {
        super(o);
        this.mode = mode;
    }

    @Override
    public String type() {
        return "h2";
    }

    public String mode() {
        return mode;
    }
}
