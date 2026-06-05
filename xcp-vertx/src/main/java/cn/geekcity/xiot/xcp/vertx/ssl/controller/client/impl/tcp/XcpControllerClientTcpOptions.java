package cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.tcp;

import io.vertx.core.net.NetClientOptions;

import java.util.concurrent.TimeUnit;

/**
 * 扩展设计: 基于 NetClientOptions 扩展自定义参数.
 *
 * @author malongbo
 */
public class XcpControllerClientTcpOptions extends NetClientOptions {

    public static final int DEFAULT_KEEP_ALIVE_INTERVAL = 30;
    public static final String DEFAULT_DEFAULT_HOST = "localhost";
    public static final int DEFAULT_DEFAULT_PORT = 9090;

    private int keepAliveInterval = DEFAULT_KEEP_ALIVE_INTERVAL;
    private String defaultHost = DEFAULT_DEFAULT_HOST;
    private int defaultPort = DEFAULT_DEFAULT_PORT;

    public XcpControllerClientTcpOptions() {
        super();
        super.setIdleTimeoutUnit(TimeUnit.SECONDS);
    }


    /**
     * Get keep alive interval in seconds.
     *
     * @return the keep alive interval (in seconds)
     */
    public int getKeepAliveInterval() {
        return keepAliveInterval;
    }

    /**
     * Set the keep alive interval in seconds.
     *
     * @param keepAliveInterval keep alive interval in seconds
     * @return current options instance
     */
    public XcpControllerClientTcpOptions setKeepAliveInterval(int keepAliveInterval) {
        if (keepAliveInterval < 1) {
            throw new IllegalArgumentException("Invalid keep alive interval " + keepAliveInterval);
        }
        this.keepAliveInterval = keepAliveInterval;
        return this;
    }

    public String getDefaultHost() {
        return this.defaultHost;
    }

    public int getDefaultPort() {
        return this.defaultPort;
    }

    public XcpControllerClientTcpOptions setDefaultHost(String host) {
        this.defaultHost = host;
        return this;
    }

    public XcpControllerClientTcpOptions setDefaultPort(int port) {
        this.defaultPort = port;
        return this;
    }
}