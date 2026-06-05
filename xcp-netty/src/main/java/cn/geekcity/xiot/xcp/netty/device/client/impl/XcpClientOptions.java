package cn.geekcity.xiot.xcp.netty.device.client.impl;

/**
 * xcp client options
 */
public class XcpClientOptions {

    /**
     * default max message size
     */
    public static final int DEFAULT_MAX_MESSAGE_SIZE = 1024 * 4;

    /**
     * default idle timeout
     */
    public static final int DEFAULT_IDLE_TIME_SECONDS = 30;

    private int maxMessageSize = DEFAULT_MAX_MESSAGE_SIZE;
    private int idleTimeSeconds = DEFAULT_IDLE_TIME_SECONDS;

    /**
     * construct
     */
    public XcpClientOptions() {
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
     * get idle timeout
     * @return seconds
     */
    public int getIdleTimeSeconds() {
        return idleTimeSeconds;
    }

    /**
     * set max message size
     * @param maxMessageSize size
     * @return this
     */
    public XcpClientOptions setMaxMessageSize(int maxMessageSize) {
        this.maxMessageSize = maxMessageSize;
        return this;
    }

    /**
     * set idle timeout
     * @param keepAliveTimeSeconds seconds
     * @return this
     */
    public XcpClientOptions setIdleTimeSeconds(int keepAliveTimeSeconds) {
        this.idleTimeSeconds = keepAliveTimeSeconds;
        return this;
    }
}