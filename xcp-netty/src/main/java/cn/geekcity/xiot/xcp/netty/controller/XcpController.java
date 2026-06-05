package cn.geekcity.xiot.xcp.netty.controller;

import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;

/**
 * XcpController
 */
public interface XcpController {

    /**
     * Connects to an XCP server calling connectHandler after connection
     *
     * @param host  hostname/ip address of the XCP server
     * @param port  port of the XCP server
     * @param handler  handler called when the asynchronous verify call ends
     * @return  current XCP Controller instance
     */
    XcpController connect(String host, int port, XcpCompletedHandler<Void> handler);

    /**
     * Disconnects from the XCP server
     *
     * @param handler handler called when asynchronous disconnect call ends
     * @return current XCP Controller instance
     */
    XcpController disconnect(XcpCompletedHandler<Void> handler);

    /**
     * Set a handler that will be called when the connection with server is closed
     *
     * @param handler handler to call
     * @return current XCP Controller instance
     */
    XcpController closeHandler(XcpAsyncHandler<Void> handler);

    /**
     * Set a handler that will be called when the query received
     *
     * @param method method of query
     * @param handler handler to call
     * @return current XCP Controller instance
     */
    XcpController addQueryHandler(String method, XcpAsyncHandler<IQQuery> handler);

    /**
     * Send a query and handler will be called when the response for query received
     *
     * @param query query to send
     * @param handler result handler to call
     * @return current XCP Controller instance
     */
    XcpController sendQuery(IQQuery query, XcpCompletedHandler<IQResult> handler);

    /**
     * Send a result
     *
     * @param result result to send
     * @return current XCP Controller instance
     */
    XcpController sendResult(IQResult result);

    /**
     * Send a error
     *
     * @param error error to send
     * @return current XCP Controller instance
     */
    XcpController sendError(IQError error);

    /**
     * get next id for message
     *
     * @return next id
     */
    String nextId();
}