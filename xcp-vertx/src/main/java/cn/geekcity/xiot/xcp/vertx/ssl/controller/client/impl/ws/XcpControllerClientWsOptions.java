package cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.ws;

import cn.geekcity.xiot.spec.constant.Constant;
import io.vertx.core.http.HttpClientOptions;

import java.util.concurrent.TimeUnit;

/**
 * 扩展设计: 基于 HttpClientOptions 扩展自定义参数.
 *
 * @author malongbo
 */
public class XcpControllerClientWsOptions extends HttpClientOptions {
    public static final TimeUnit DEFAULT_IDLE_TIMEOUT_UNIT = TimeUnit.SECONDS;
    public static final int DEFAULT_KEEP_ALIVE_INTERVAL = 60;

    // keep alive interval in seconds
    private int keepAliveInterval = DEFAULT_KEEP_ALIVE_INTERVAL;
    private String defaultWebsocketUri = Constant.CONTROLLER_URI;

    public XcpControllerClientWsOptions() {
        super();
        setIdleTimeoutUnit(DEFAULT_IDLE_TIMEOUT_UNIT);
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
    public XcpControllerClientWsOptions setKeepAliveInterval(int keepAliveInterval) {
        if (keepAliveInterval < 1) {
            throw new IllegalArgumentException("Invalid keep alive interval " + keepAliveInterval);
        }
        this.keepAliveInterval = keepAliveInterval;
        return this;
    }

    public String getDefaultWebsocketUri() {
        return this.defaultWebsocketUri;
    }

    public XcpControllerClientWsOptions setDefaultWebsocketUri(String uri) {
        this.defaultWebsocketUri = uri;
        return this;
    }
}
