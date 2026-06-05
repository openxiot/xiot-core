package cn.geekcity.xiot.xcp.netty.common.handler;

import cn.geekcity.xiot.spec.error.IotError;

/**
 * @author ouyang
 */
public interface XcpCompletedHandler<T> {

    /**
     *  handler called when the asynchronous succeed
     * @param value value
     */
    void onSucceeded(T value);

    /**
     *  handler called when the asynchronous failed
     * @param e exception
     */
    void onFailed(IotError e);
}