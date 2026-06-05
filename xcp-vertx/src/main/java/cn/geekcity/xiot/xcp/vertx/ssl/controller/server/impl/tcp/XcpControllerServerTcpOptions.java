package cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.tcp;

import io.vertx.core.net.NetServerOptions;

import java.util.concurrent.TimeUnit;

/**
 * 扩展设计: 基于 NetServerOptions 扩展自定义参数.
 *
 * @author malongbo
 */
public class XcpControllerServerTcpOptions extends NetServerOptions {

    public static final int DEFAULT_KEEP_ALIVE_TIMEOUT = 90;

    // timeout on client alive in second
    private int keepAliveTimeout = DEFAULT_KEEP_ALIVE_TIMEOUT;

    public XcpControllerServerTcpOptions() {
        super();
        super.setIdleTimeoutUnit(TimeUnit.SECONDS);
    }

    public XcpControllerServerTcpOptions setKeepAliveTimeout(int keepAliveTimeout) {
        this.keepAliveTimeout = keepAliveTimeout;
        return this;
    }

    public int getKeepAliveTimeout() {
        return this.keepAliveTimeout;
    }
}