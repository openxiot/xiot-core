package cn.geekcity.xiot.xcp.netty.common.handler;

/**
 * XcpAsyncBiHandler
 * @param <T> Param1
 * @param <K> Param2
 */
public interface XcpAsyncBiHandler<T, K> {

    /**
     * handle async result
     * @param one Param1
     * @param two Param2
     */
    void handle(T one, K two);
}