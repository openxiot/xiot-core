package cn.geekcity.xiot.xcp.netty.device.server.impl;

/**
 * @author ouyang
 */
public class XcpServerOptions {

    /**
     * default max message
     */
    public static final int DEFAULT_MAX_MESSAGE_SIZE = 1024 * 4;

    /**
     * default keepalive time
     */
    public static final int DEFAULT_KEEP_ALIVE_TIME_SECONDS = 30;

    private int maxMessageSize = DEFAULT_MAX_MESSAGE_SIZE;
    private int keepAliveTimeSeconds = DEFAULT_KEEP_ALIVE_TIME_SECONDS;
    private int port = 0;

    /**
     * construct server options
     */
    public XcpServerOptions() {
        super();
    }

    /**
     * getMaxMessageSize
     * @return size
     */
    public int getMaxMessageSize() {
        return maxMessageSize;
    }

    /**
     * getKeepAliveTimeSeconds
     * @return seconds
     */
    public int getKeepAliveTimeSeconds() {
        return keepAliveTimeSeconds;
    }

    /**
     * getPort
     * @return port
     */
    public int getPort() {
        return port;
    }

    /**
     * set maxMessageSize
     * @param maxMessageSize size
     * @return this
     */
    public XcpServerOptions setMaxMessageSize(int maxMessageSize) {
        this.maxMessageSize = maxMessageSize;
        return this;
    }

    /**
     * set keepalive value
     * @param keepAliveTimeSeconds seconds
     * @return this
     */
    public XcpServerOptions setKeepAliveTimeSeconds(int keepAliveTimeSeconds) {
        this.keepAliveTimeSeconds = keepAliveTimeSeconds;
        return this;
    }

    /**
     * set server port
     * @param port port
     */
    public void setPort(int port) {
        this.port = port;
    }
}