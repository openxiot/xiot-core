package cn.geekcity.xiot.xcp.netty.device.client;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.stanza.message.Message;

/**
 * @author ouyang
 */
public interface XcpClient {

    /**
     * Connects to an XCP server calling connectHandler after connection
     *
     * @param host  hostname/ip address of the XCP server
     * @param port  port of the XCP server
     * @param handler  handler called when the asynchronous verify call ends
     * @return  current XCP client instance
     */
    XcpClient connect(String host, int port, XcpCompletedHandler<Void> handler);

    /**
     * Disconnects from the XCP server
     *
     * @param handler handler called when asynchronous disconnect call ends
     * @return current XCP client instance
     */
    XcpClient disconnect(XcpCompletedHandler<Void> handler);

    /**
     * Set a handler that will be called when the connection with server is closed
     *
     * @param handler handler to call
     * @return current XCP client instance
     */
    XcpClient closeHandler(XcpAsyncHandler<Void> handler);

    /**
     * Set a handler that will be called when the query received
     *
     * @param method method of query
     * @param handler handler to call
     * @return current XCP client instance
     */
    XcpClient addQueryHandler(String method, XcpAsyncHandler<IQQuery> handler);

    /**
     * Set a handler that will be called when the message received
     *
     * @param topic topic of message
     * @param handler handler to call
     * @return current XCP client instance
     */
    XcpClient addMessageHandler(String topic, XcpAsyncHandler<Message<? extends Notice>> handler);

    /**
     * Send a query and handler will be called when the response for query received
     *
     * @param query query to send
     * @param handler result handler to call
     * @return current XCP client instance
     */
    XcpClient sendQuery(IQQuery query, XcpCompletedHandler<IQResult> handler);

    /**
     * Send a result
     *
     * @param result result to send
     * @return current XCP client instance
     */
    XcpClient sendResult(IQResult result);

    /**
     * Send a error
     *
     * @param error error to send
     * @return current XCP client instance
     */
    XcpClient sendError(IQError error);

    /**
     * Send a message
     *
     * @param message message to send
     * @return current XCP client instance
     */
    XcpClient sendMessage(Message<? extends Notice> message);

    /**
     * get next id for message
     *
     * @return next id
     */
    String nextId();

    /**
     * get connection status
     *
     * @return connected or disconnected
     */
    boolean connected();

    /**
     * get device id
     *
     * @return current device identifier for the XCP client instance
     */
    String did();

    /**
     * get device type
     *
     * @return current device type for the XCP client instance
     */
    String type();
}