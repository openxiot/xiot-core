package cn.geekcity.xiot.xcp.vertx.ssl.controller.client;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.tcp.XcpControllerClientTcpImpl;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.tcp.XcpControllerClientTcpOptions;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.ws.XcpControllerClientWsImpl;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.ws.XcpControllerClientWsOptions;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;

/**
 * xcp controller client interface.
 *
 * @author ouyang
 */
public interface XcpControllerClient {

    static XcpControllerClient createTcp(Vertx vertx, StanzaCodec codec) {
        return new XcpControllerClientTcpImpl(vertx, new XcpControllerClientTcpOptions(), codec);
    }

    static XcpControllerClient createTcp(Vertx vertx, XcpControllerClientTcpOptions options, StanzaCodec codec) {
        return new XcpControllerClientTcpImpl(vertx, options, codec);
    }

    static XcpControllerClient createWs(Vertx vertx, StanzaCodec codec) {
        return new XcpControllerClientWsImpl(vertx, new XcpControllerClientWsOptions(), codec);
    }

    static XcpControllerClient createWs(Vertx vertx, XcpControllerClientWsOptions options, StanzaCodec codec) {
        return new XcpControllerClientWsImpl(vertx, options, codec);
    }

    /**
     * 建立与XcpController的客户端连接。
     *
     * @param verifiedHandler 验证结果的处理回调。当连接验证成功或失败时，此处理器将被调用。
     *                        参数为一个异步结果，其中包含IQ类型的对象，表示验证的响应。
     * @return 返回一个XcpControllerClient实例，用于后续的通信操作。
     */
    XcpControllerClient connect(Handler<AsyncResult<IQ>> verifiedHandler);


    /**
     * Connects to an XCP server calling connectHandler after connection
     *
     * @param token token for user
     * @param verifiedHandler handler called when the asynchronous verify call ends
     * @return current client instance
     */
    @Fluent
    XcpControllerClient connect(String token, Handler<AsyncResult<IQ>> verifiedHandler);

    /**
     * Disconnects valueOf the XCP server
     *
     * @return current client instance
     */
    @Fluent
    XcpControllerClient disconnect();

    /**
     * Disconnects valueOf the XCP server calling disconnectHandler after disconnection
     *
     * @param disconnectHandler handler called when asynchronous disconnect call ends
     * @return current client instance
     */
    @Fluent
    XcpControllerClient disconnect(Handler<AsyncResult<Void>> disconnectHandler);

    /**
     * Set a handler that will be called when the connection with server is closed
     *
     * @param closeHandler handler to call
     * @return current client instance
     */
    @Fluent
    XcpControllerClient closeHandler(Handler<Void> closeHandler);

    /**
     * Set an exception handler for the client, that will be called when an error happens
     * in internal netty structures.
     * <p>
     * {@code io.netty.handler.codec.DecoderException} can be one of the cause
     *
     * @param handler the exception handler
     * @return current client instance
     */
    @Fluent
    XcpControllerClient exceptionHandler(Handler<Throwable> handler);

    /**
     * Set a handler that will be called when the notification received
     *
     * @param topic   topic of message
     * @param handler handler to call
     * @return current client instance
     */
    @Fluent
    XcpControllerClient addMessageHandler(String topic, Handler<Message<? extends Notice>> handler);

    /**
     * Send a query and handler will be called when the response for query received
     *
     * @param query   query to send
     * @param handler result handler to call
     * @return current client instance
     */
    @Fluent
    XcpControllerClient send(IQQuery query, Handler<AsyncResult<IQ>> handler);

    /**
     * Send a query and handler will be called when the response for query received
     *
     * @param query     query to send
     * @param handler   result handler to call
     * @param timeoutMS timeout(ms)
     * @return current client instance
     */
    @Fluent
    XcpControllerClient send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeoutMS);

    /**
     * get next id for message
     *
     * @return next id
     */
    String nextStanzaId();

    /**
     * get connection status
     *
     * @return connected or not connect
     */
    boolean connected();
}