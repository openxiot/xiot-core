package cn.geekcity.xiot.xcp.vertx.ssl.controller.server;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.XcpControllerHandler;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.tcp.XcpControllerServerTcpImpl;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.tcp.XcpControllerServerTcpOptions;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.ws.XcpControllerServerWsImpl;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.ws.XcpControllerServerWsOptions;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;

import java.util.function.BiFunction;

/**
 * controller server interface.
 *
 * @author ouyang
 */
public interface XcpControllerServer {

    /**
     * create xcp controller server over tcp, with default options.
     * @param vertx a vertx instance
     * @param codec a stanzaCodec instance
     * @return controller server
     */
    static XcpControllerServer createTcp(Vertx vertx, StanzaCodec codec) {
        return createTcp(vertx, new XcpControllerServerTcpOptions(), codec);
    }

    /**
     * Create xcp controller server over tcp.
     *
     * @param vertx a vertx instance
     * @param options server options
     * @param codec a stanzaCodec instance
     * @return controller server
     */
    static XcpControllerServer createTcp(Vertx vertx, XcpControllerServerTcpOptions options, StanzaCodec codec) {
        return new XcpControllerServerTcpImpl(vertx, options, codec);
    }

    /**
     * Create xcp controller server over websocket.
     *
     * @param vertx a vertx instance
     * @param webui WebUI资源路径，默认为null
     * @param codec a stanzaCodec instance
     * @param handler xcp controller handler
     * @return xcp controller server over websocket
     */
    static XcpControllerServer createWs(Vertx vertx, String webui, StanzaCodec codec, XcpControllerHandler handler) {
        return createWs(vertx, webui, codec, handler,null);
    }

    /**
     * Create xcp controller server over websocket.
     *
     * @param vertx a vertx instance
     * @param webui WebUI资源路径，默认为null
     * @param codec a stanzaCodec instance
     * @param handler xcp controller handler
     * @param authorize 授权认证接口，通过token来验证用户身份，用于APP的事件通知。
     * @return xcp controller server over websocket
     */
    static XcpControllerServer createWs(
            Vertx vertx,
            String webui,
            StanzaCodec codec,
            XcpControllerHandler handler,
            BiFunction<String, String, Future<String>> authorize
    ) {
        return createWs(vertx, webui, new XcpControllerServerWsOptions(), codec, handler, authorize);
    }

    /**
     * Create xcp controller server over websocket.
     *
     * @param vertx a vertx instance
     * @param webui WebUI资源路径，默认为null
     * @param options server options
     * @param codec a stanzaCodec instance
     * @param handler xcp controller handler
     * @return xcp controller server over websocket
     */
    static XcpControllerServer createWs(
            Vertx vertx,
            String webui,
            XcpControllerServerWsOptions options,
            StanzaCodec codec,
            XcpControllerHandler handler
    ) {
        return  new XcpControllerServerWsImpl(vertx, webui, options, codec, handler,null);
    }

    /**
     * Create xcp controller server over websocket.
     *
     * @param vertx a vertx instance
     * @param webui WebUI资源路径，默认为null
     * @param options server options
     * @param codec a stanzaCodec instance
     * @param handler xcp controller handler
     * @param authorize 授权认证接口，通过token来验证用户身份，用于APP的事件通知。
     * @return xcp controller server over websocket
     */
    static XcpControllerServer createWs(
            Vertx vertx,
            String webui,
            XcpControllerServerWsOptions options,
            StanzaCodec codec,
            XcpControllerHandler handler,
            BiFunction<String, String, Future<String>> authorize
    ) {
        return  new XcpControllerServerWsImpl(vertx, webui, options, codec, handler, authorize);
    }

    /**
     * Start the server listening for incoming connections using the specified options
     * through the constructor.
     *
     * @param listenHandler handler called when the asynchronous listen call ends
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerServer listen(Handler<AsyncResult<XcpControllerServer>> listenHandler);

    /**
     * 监听XcpControllerServer的未来实例。
     * 该方法用于异步启动一个XcpControllerServer服务，并返回一个代表该服务的Future对象。
     * 通过这个Future对象，可以在服务启动完成时获取到XcpControllerServer的实例。
     *
     * @return xcp controller server
     */
    Future<XcpControllerServer> listen();

    /**
     * Start the server listening for incoming connections on the port specified but on
     * "0.0.0.0" as host. It ignores any options specified through the constructor.
     *
     * @param port          the port to listen on
     * @param listenHandler handler called when the asynchronous listen call ends
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerServer listen(int port, Handler<AsyncResult<XcpControllerServer>> listenHandler);

    /**
     * 监听指定端口以启动XcpControllerServer。
     *
     * @param port 指定监听的端口号。
     * @return 返回一个Future对象，该对象封装了XcpControllerServer的实例，允许异步访问或操作服务器。
     */
    Future<XcpControllerServer> listen(int port);

    /**
     * Start the server listening for incoming connections on the port and host specified.
     * It ignores any options specified through the constructor.
     *
     * @param host          the host to listen on
     * @param port          the port to listen on
     * @param listenHandler handler called when the asynchronous listen call ends
     * @return a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerServer listen(String host, int port,  Handler<AsyncResult<XcpControllerServer>> listenHandler);

    /**
     * 监听指定地址和端口以启动XcpControllerServer。
     *
     * @param host 要监听的主机地址，格式为IP地址或域名。
     * @param port 要监听的端口号。
     * @return 返回一个Future对象，该对象封装了XcpControllerServer的异步操作结果。
     */
    Future<XcpControllerServer> listen(String host, int port);

    /**
     * The actual port the server is listening on. This is useful if you bound the server specifying 0 as port number
     * signifying an ephemeral port
     *
     * @return the actual port the server is listening on.
     */
    int actualPort();

    /**
     * Close the server.
     * The close happens asynchronously and the server may not be closed until some time after the call has returned.
     *
     * @return future
     */
    Future<Void> close();

    /**
     * Set a handler that will be called when the connection with server is closed.
     *
     * @param closeHandler handler to call
     * @return current client instance
     */
    @Fluent
    XcpControllerServer closeHandler(Handler<Void> closeHandler);

    /**
     * Set an exception handler for the client, that will be called when an error happens.
     * in internal netty structures.
     * {@code io.netty.handler.codec.DecoderException} can be one of the cause
     *
     * @param handler the exception handler
     * @return current client instance
     */
    @Fluent
    XcpControllerServer exceptionHandler(Handler<Throwable> handler);

    /**
     * Set a handler that will be called when the query received.
     *
     * @param method method of query
     * @param handler handler to call
     * @return current client instance
     */
    @Fluent
    XcpControllerServer addQueryHandler(String method, BiFunction<XcpControllerEndpoint, IQQuery, Future<IQ>> handler);

    /**
     * send a message to all client
     *
     * @param message the notice message
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerServer send(Message<? extends Notice> message);

    /**
     * send a message to a client for user
     *
     * @param userId the userId of client, null for all client
     * @param homeId the homeId for user (optional)
     * @param message the notice message
     * @return  a reference to this, so the API can be used fluently
     */
    @Fluent
    XcpControllerServer send(String userId, String homeId, Message<? extends Notice> message);
}