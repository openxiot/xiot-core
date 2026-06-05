package cn.geekcity.xiot.xcp.vertx.ssl.event.client.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.NoticeCodec;
import cn.geekcity.xiot.xcp.vertx.ssl.event.client.XcpEventClient;
import cn.geekcity.xiot.xcp.vertx.ssl.event.client.impl.packet.XcpEventPacketParser;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.*;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;

import java.util.*;

/**
 * SSE Client 实现.
 */
public class XcpEventClientImpl implements XcpEventClient {

    private static final String SSE_EVENT_HEARTBEAT = "heartbeat";
    private final Logger logger = LoggerFactory.getLogger(XcpEventClientImpl.class.getSimpleName());
    private final HttpClient client;
    private final XcpEventPacketParser parser;
    private final Map<String, XcpEventHandler> handlers = new HashMap<>();
    private Handler<Throwable> exceptionHandler;
    private boolean connected = false;

    public XcpEventClientImpl(Vertx vertx, HttpClientOptions options) {
        this.client = vertx.createHttpClient(options);
        this.parser = XcpEventPacketParser.create();
    }

    @Override
    public XcpEventClient addEventHandler(String event, NoticeCodec<? extends Notice, JsonObject> codec, Handler<Notice> handler) {
        this.handlers.put(event, new XcpEventHandler(codec, handler));
        return this;
    }

    @Override
    public boolean connected() {
        return connected;
    }

    @Override
    public XcpEventClient exceptionHandler(Handler<Throwable> handler) {
        exceptionHandler = handler;
        return this;
    }

    @Override
    public XcpEventClient connect(String host, int port, String path, Handler<AsyncResult<Void>> handler) {
        logger.info(String.format("start connect to server %s:%d%s", host, port, path));

        if (this.connected) {
            logger.warn("already connected to server, you do not need to connect again!");
            return this;
        }

        client.request(HttpMethod.GET, port, host, path)
                .onSuccess(req -> {
                    req.putHeader("Accept", "text/event-stream");
                    req.putHeader("Cache-Control", "no-cache");
                    req.putHeader("Connection", "keep-alive");
                    req.send()
                            .onSuccess(response -> {
                                if (response.statusCode() == 200) {
                                    connected = true;
                                    handler.handle(Future.succeededFuture());
                                    handleConnection(response);
                                } else {
                                    handler.handle(Future.failedFuture(response.statusCode() + " " + response.statusMessage()));
                                }
                            })
                            .onFailure(e -> {
                                handler.handle(Future.failedFuture(e));
                            });
                })
                .onFailure(e -> {
                    handler.handle(Future.failedFuture(e));
                });

        return this;
    }

    @Override
    public XcpEventClient disconnect() {
        this.client.close();
        return this;
    }

    private void handleConnection(HttpClientResponse response) {
        response.handler(this::onReceived);
        response.endHandler(this::onEnd);
        response.exceptionHandler(this::onException);
    }

    private void onEnd(Void event) {
        logger.info("onEnd");
        this.connected = false;
    }

    private void onException(Throwable cause) {
        logger.info("onException: " + cause.getMessage());

        this.connected = false;

        if (this.exceptionHandler != null) {
            this.exceptionHandler.handle(cause);
        }
    }

    // event: property-changed
    // id: event-id-1
    // retry: 3000
    // data: {"type":"property-changed","payload":{"property":{"pid":"aaaa.1.3","value":"hello"}}}
    private void onReceived(Buffer buffer) {
        parser.parse(buffer);

        if (! parser.completed()) {
            return;
        }

        String event = parser.event();
        if (event == null) {
            return;
        }

        XcpEventHandler handler = handlers.get(event);
        if (handler == null) {
            logger.debug("event handler not found: " + event);
            return;
        }

        handler.handle(parser.data());
    }
}
