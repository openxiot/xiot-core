package cn.geekcity.xiot.resty.config.typedef.backend;

import cn.geekcity.xiot.resty.config.typedef.backend.server.ServerConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.consumer.ConsumerConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.dispatcher.DispatcherConfig;
import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.JdbcConfiguration;

import java.util.List;
import java.util.Map;

public class BackendConfig {

    private final List<String> proxy;
    private JdbcConfiguration database;

    // for controller-event, device-event, controller-ruleengine
    private final ConsumerConfig consumer;
    private final Map<String, DispatcherConfig> dispatcher;

    // for device-accesspoint
    private final ServerConfig server;

    // for open-login
    private final Jwt jwt;

    public BackendConfig(List<String> proxy) {
        this(proxy, null, null, null, null, null);
    }

    public BackendConfig(List<String> proxy, JdbcConfiguration database) {
        this(proxy, database, null, null, null, null);
    }

    public BackendConfig(
            List<String> proxy,
            JdbcConfiguration database,
            ConsumerConfig consumer,
            Map<String, DispatcherConfig> dispatcher,
            ServerConfig server,
            Jwt jwt
    ) {
        this.proxy = proxy;
        this.database = database;
        this.consumer = consumer;
        this.dispatcher = dispatcher;
        this.server = server;
        this.jwt = jwt;
    }

    public List<String> proxy() {
        return proxy;
    }

    public JdbcConfiguration database() {
        return database;
    }

    public BackendConfig database(JdbcConfiguration database) {
        this.database = database;
        return this;
    }

    public ConsumerConfig consumer() {
        return consumer;
    }

    public Map<String, DispatcherConfig> dispatcher() {
        return dispatcher;
    }

    public ServerConfig server() {
        return server;
    }

    public Jwt jwt() {
        return jwt;
    }
}
