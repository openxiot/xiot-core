package cn.geekcity.xiot.xcp.netty.device.server;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;

/**
 * XcpExecutor
 */
public interface XcpExecutor {

    /**
     * send the query that will be called when the server is actually invoked (or has failed).
     *
     * @param query the query invocation
     * @param handler the handler called on completion
     */
    void execute(IQQuery query, XcpCompletedHandler<IQResult> handler);
}