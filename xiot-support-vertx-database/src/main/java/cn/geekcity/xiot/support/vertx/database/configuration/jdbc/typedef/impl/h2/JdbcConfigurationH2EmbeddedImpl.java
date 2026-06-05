package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.h2;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.JdbcConfigurationH2Impl;
import io.vertx.core.json.JsonObject;

public class JdbcConfigurationH2EmbeddedImpl extends JdbcConfigurationH2Impl {

    private final String path;

    public JdbcConfigurationH2EmbeddedImpl(JsonObject o, String mode, String path) {
        super(o, mode);
        this.path = path;
    }

    public String path() {
        return path;
    }
}
