package cn.geekcity.xiot.xcp.vertx.ssl.controller.server;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import io.vertx.codegen.annotations.CacheReturn;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.net.SocketAddress;

import java.util.function.BiFunction;

/**
 * resolve socket event and send data to client
 * @author malongbo
 */
public interface XcpControllerEndpoint {
    /**
     * Close the endpoint, so the connection with remote XCP client
     */
    void close();

    /**
     * 获取用户ID
     *
     * @return 返回用户的唯一标识符，类型为String
     */
    @CacheReturn
    String userId();

    /**
     * 设置家庭ID
     * @param homeId 家庭ID
     */
    void homeId(String homeId);

    /**
     * 获取家庭ID
     *
     * @return 返回家庭的唯一标识符，类型为String
     */
    @CacheReturn
    String homeId();

    /**
     * get endpoint id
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
     * @return  if the connection between remote client and local controller is established/open
     */
    boolean connected();

    /**
     * Set a disconnect handler on the XCP controller. This handler is called when a DISCONNECT
     * message is received by the remote XCP client
     *
     * @param handler the handler
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint closeHandler(Handler<Void> handler);

    /**
     * Set an exception handler. This will be called when an error at protocol level happens
     *
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint exceptionHandler(Handler<Throwable> handler);

    /**
     * Inactive handler, This will be called when controlpoint inactive
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint inactiveHandler(Handler<XcpControllerEndpoint> handler);

    /**
     * Set a query handler. This will be called when a query received
     *
     * @param handler the handler
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint queryHandler(BiFunction<XcpControllerEndpoint, IQQuery, Future<IQ>> handler);

    /**
     * send a result for query
     *
     * @param result the result for query
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint send(IQResult result);

    /**
     * Set an error for query
     *
     * @param error the error for query
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint send(IQError error);

    /**
     * Set a message
     *
     * @param message the notice message
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerEndpoint send(Message<? extends Notice> message);
}
