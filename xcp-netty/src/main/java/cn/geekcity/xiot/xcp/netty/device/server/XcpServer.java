package cn.geekcity.xiot.xcp.netty.device.server;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;

/**
 * XcpServer
 */
public interface XcpServer {

    /**
     * Start the server listening for incoming connections using the specified options
     * through the constructor
     *
     * @return a reference to this, so the API can be used fluently
     */
    XcpServer listen();

    /**
     * Start the server listening for incoming connections on the port specified but on
     * "0.0.0.0" as host. It ignores any options specified through the constructor
     *
     * @param port the port to listen on
     * @return a reference to this, so the API can be used fluently
     */
    XcpServer listen(int port);

    /**
     * The actual port the server is listening on. This is useful if you bound the server specifying 0 as port number
     * signifying an ephemeral port
     *
     * @return the actual port the server is listening on.
     */
    int actualPort();

    /**
     * Close the server.
     * <p>
     * The close happens asynchronously and the server may not be closed until some time after the call has returned.
     */
    void close();

    /**
     * send the query that will be called when the server is actually invoked (or has failed).
     *
     * @param query the query invocation
     * @param handler the handler called on completion
     */
    void execute(IQQuery query, XcpCompletedHandler<IQResult> handler);

//    /**
//     * send the query that will be called when the server is actually invoked (or has failed).
//     *
//     * @param intent the intent for get properties
//     * @param handler the handler called on completion
//     */
//    void getProperties(GetPropertyIntent intent, Handler<AsyncResult<GetPropertyIntent>> handler);
//
//    /**
//     * send the query that will be called when the server is actually invoked (or has failed).
//     *
//     * @param intent the intent for set properties
//     * @param handler the handler called on completion
//     */
//    void setProperties(SetPropertyIntent intent, Handler<AsyncResult<SetPropertyIntent>> handler);
//
//    /**
//     * send the query that will be called when the server is actually invoked (or has failed).
//     *
//     * @param intent the intent for invoke actions
//     * @param handler the handler called on completion
//     */
//    void invokeActions(InvokeActionIntent intent, Handler<AsyncResult<InvokeActionIntent>> handler);
}