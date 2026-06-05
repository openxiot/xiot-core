package cn.geekcity.xiot.xcp.vertx.ssl.event.client;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.NoticeCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.vertx.ssl.event.client.impl.XcpEventClientImpl;
import io.vertx.codegen.annotations.Fluent;
import io.vertx.core.AsyncResult;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.core.json.JsonObject;

/**
 * xcp event client interface.
 *
 * @author ouyang
 */
public interface XcpEventClient {

    static XcpEventClient create(Vertx vertx) {
        return create(vertx, new HttpClientOptions());
    }

    static XcpEventClient create(Vertx vertx, HttpClientOptions options) {
        return new XcpEventClientImpl(vertx, options);
    }

    /**
     * 建立与XcpEvent的客户端连接。
     *
     * @param host XCP Event Server host
     * @param port XCP Event Server port
     * @param path XCP Event Server path
     * @param handler 当连接成功或失败时，此处理器将被调用。
     * @return 返回一个XcpEventClient实例，用于后续的通信操作。
     */
    XcpEventClient connect(String host, int port, String path, Handler<AsyncResult<Void>> handler);

    /**
     * Disconnects valueOf the XCP server
     *
     * @return current client instance
     */
    @Fluent
    XcpEventClient disconnect();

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
    XcpEventClient exceptionHandler(Handler<Throwable> handler);

    /**
     * Set a handler that will be called when the notification received
     *
     * @param event   event name
     * @param codec   data codec
     * @param handler handler to call
     * @return current client instance
     */
    @Fluent
    XcpEventClient addEventHandler(String event, NoticeCodec<? extends Notice, JsonObject> codec, Handler<Notice> handler);

    /**
     * get connection status
     *
     * @return connected or not connect
     */
    boolean connected();
}