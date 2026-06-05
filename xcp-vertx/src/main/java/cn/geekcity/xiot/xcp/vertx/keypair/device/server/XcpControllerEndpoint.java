package cn.geekcity.xiot.xcp.vertx.keypair.device.server;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import io.vertx.codegen.annotations.CacheReturn;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.net.SocketAddress;

import java.util.function.Function;

/**
 * @author ouyang
 */
public interface XcpControllerEndpoint {

    /**
     * Close the controlpoint, so the connection with remote XCP client
     */
    void close();

    /**
     * get controlpoint id
     * @return the control point identifier as provided by the remote XCP client
     */
    @CacheReturn
    String id();

    /**
     * get remote address
     * @return the remote address for this socket
     */
    @CacheReturn
    SocketAddress remoteAddress();

    /**
     * get local address
     * @return the local address for this socket
     */
    @CacheReturn
    SocketAddress localAddress();

    /**
     * connected
     * @return  if the connection between remote client and local controlpoint is established/open
     */
    boolean connected();

    /**
     * Set a disconnect handler on the XCP controlpoint. This handler is called when a DISCONNECT
     * message is received by the remote XCP client
     *
     * @param handler the handler
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint disconnectHandler(Handler<Void> handler);

    /**
     * Set an exception handler. This will be called when an error at protocol level happens
     *
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint exceptionHandler(Handler<Throwable> handler);

    /**
     * Set an query handler. This will be called when an query received
     *
     * @param method the method of query
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint addQueryHandler(String method, Function<IQQuery, Future<IQ>> handler);

    /**
     * Send a query. This will be called when an result received
     *
     * @param query the query
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint send(IQQuery query, Handler<AsyncResult<IQ>> handler);

    /**
     * Send a query. This will be called when an result received
     *
     * @param query the query
     * @param handler the handler
     * @param timeoutMS timeout(ms)
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeoutMS);

    /**
     * send a result for query
     *
     * @param result the result for query
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint send(IQResult result);

    /**
     * Set a error for query
     *
     * @param error the error for query
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint send(IQError error);

    /**
     * Set a error or result
     *
     * @param resultOrError the result or error for query
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint send(IQ resultOrError);

    /**
     * Set a message
     *
     * @param message the notice message
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint send(Message<? extends Notice> message);
}