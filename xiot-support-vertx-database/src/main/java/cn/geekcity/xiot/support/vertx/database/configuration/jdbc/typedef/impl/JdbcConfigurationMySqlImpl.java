package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.JdbcConfiguration;
import io.vertx.core.json.JsonObject;

public class JdbcConfigurationMySqlImpl extends JdbcConfiguration {

    private final String host;
    private final int port;
    private final String database;

    public JdbcConfigurationMySqlImpl(String host, int port, String database, JsonObject o) {
        super(o);
        this.host = host;
        this.port = port;
        this.database = database;
    }

    @Override
    public String type() {
        return "mysql";
    }

    public String host() {
        return host;
    }
//
//    public JdbcConfigurationMySqlImpl host(String host) {
//        this.host = host;
//        return this;
//    }
//
    public int port() {
        return port;
    }

//    public JdbcConfigurationMySqlImpl port(int port) {
//        this.port = port;
//        return this;
//    }

    public String database() {
        return database;
    }

//    public JdbcConfigurationMySqlImpl database(String database) {
//        this.database = database;
//        return this;
//    }
}
