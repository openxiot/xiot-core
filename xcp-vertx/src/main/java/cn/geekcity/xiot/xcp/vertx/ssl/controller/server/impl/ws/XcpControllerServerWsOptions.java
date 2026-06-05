package cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.ws;

import cn.geekcity.xiot.spec.constant.Constant;
import io.vertx.core.http.HttpServerOptions;

import java.util.concurrent.TimeUnit;

/**
 * 扩展设计: 基于 HttpServerOptions 扩展自定义参数.
 *
 * @author malongbo
 */
public class XcpControllerServerWsOptions extends HttpServerOptions {
    public static final TimeUnit DEFAULT_IDLE_TIMEOUT_UNIT = TimeUnit.SECONDS;
    public static final int DEFAULT_KEEP_ALIVE_TIMEOUT = 90;

    // timeout on client alive in second
    private int keepAliveTimeout = DEFAULT_KEEP_ALIVE_TIMEOUT;
    private String websocketUri = Constant.CONTROLLER_URI;

    public XcpControllerServerWsOptions() {
        super();
        setIdleTimeoutUnit(DEFAULT_IDLE_TIMEOUT_UNIT);
    }

    public XcpControllerServerWsOptions setKeepAliveTimeout(int keepAliveTimeout) {
        this.keepAliveTimeout = keepAliveTimeout;
        return this;
    }

    public int getKeepAliveTimeout() {
        return this.keepAliveTimeout;
    }

    public String getWebsocketUri() {
        return this.websocketUri;
    }

    public XcpControllerServerWsOptions setWebsocketUri(String uri) {
        this.websocketUri = uri;
        return this;
    }
}
