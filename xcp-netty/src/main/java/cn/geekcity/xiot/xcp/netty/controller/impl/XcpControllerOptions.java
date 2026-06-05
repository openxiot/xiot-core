package cn.geekcity.xiot.xcp.netty.controller.impl;

/**
 * XcpControllerOptions
 */
public class XcpControllerOptions {

    /**
     * default max message size
     */
    public static final int DEFAULT_MAX_MESSAGE_SIZE = 1024 * 4;

    /**
     * default keepalive value
     */
    public static final int DEFAULT_KEEP_ALIVE_TIME_SECONDS = 30;

    private int maxMessageSize = DEFAULT_MAX_MESSAGE_SIZE;
    private int keepAliveTimeSeconds = DEFAULT_KEEP_ALIVE_TIME_SECONDS;

    /**
     * construct
     */
    public XcpControllerOptions() {
        super();
    }

    /**
     * get max message size
     * @return size
     */
    public int getMaxMessageSize() {
        return maxMessageSize;
    }

    /**
     * get keepalive value
     * @return keepalive value
     */
    public int getKeepAliveTimeSeconds() {
        return keepAliveTimeSeconds;
    }

    /**
     * set max message size
     * @param maxMessageSize size
     * @return this
     */
    public XcpControllerOptions setMaxMessageSize(int maxMessageSize) {
        this.maxMessageSize = maxMessageSize;
        return this;
    }

    /**
     * set keepalive value
     * @param keepAliveTimeSeconds value
     * @return this
     */
    public XcpControllerOptions setKeepAliveTimeSeconds(int keepAliveTimeSeconds) {
        this.keepAliveTimeSeconds = keepAliveTimeSeconds;
        return this;
    }
}