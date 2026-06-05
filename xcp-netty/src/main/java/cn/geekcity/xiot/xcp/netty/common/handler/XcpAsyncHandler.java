package cn.geekcity.xiot.xcp.netty.common.handler;

/**
 * Async Handler for XCP
 * @param <T> Value Type
 */
public interface XcpAsyncHandler<T> {

    /**
     * handle value
     * @param value value
     */
    void handle(T value);
}