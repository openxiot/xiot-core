package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.h2;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.JdbcConfigurationH2Impl;
import io.vertx.core.json.JsonObject;

public class JdbcConfigurationH2RemoteImpl extends JdbcConfigurationH2Impl {

    private final String host;
    private final int port;
    private final String database;

    public JdbcConfigurationH2RemoteImpl(JsonObject o, String mode, String host, int port, String database) {
        super(o, mode);
        this.host = host;
        this.port = port;
        this.database = database;
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }

    public String database() {
        return database;
    }
}
