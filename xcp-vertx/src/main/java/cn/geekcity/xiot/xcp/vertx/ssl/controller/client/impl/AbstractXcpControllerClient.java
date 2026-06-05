package cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.vertx.common.ResultHandler;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.XcpControllerClient;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.impl.logging.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 对 xcp controller client 做一些通用的实现.
 *
 * @author malongbo
 */
public abstract class AbstractXcpControllerClient implements XcpControllerClient {
    private static final String TAG = "AbstractXcpControllerClient";

    protected final Logger logger;
    protected final Vertx vertx;

    protected Handler<AsyncResult<IQ>> verifiedHandler;
    protected Handler<Void> closeHandler;
    protected Handler<Throwable> exceptionHandler;
    protected final Map<String, ResultHandler> resultHandlers = new HashMap<>();
    protected final Map<String, Handler<Message<? extends Notice>>> messageHandlers = new HashMap<>();

    protected long stanzaId = 1;
    protected String stanzaIdBase;
    protected final StanzaCodec stanzaCodec;

    protected boolean connectedToServer = false;

    public AbstractXcpControllerClient(Logger logger, Vertx vertx, StanzaCodec codec) {
        this.logger = logger;
        this.vertx = vertx;
        this.stanzaIdBase = generateId();
        this.stanzaCodec = codec;
    }

    private String generateId() {
        String[] fields = UUID.randomUUID().toString().split("-");
        return fields[fields.length - 1];
    }

    @Override
    public XcpControllerClient connect(Handler<AsyncResult<IQ>> verifiedHandler) {
        return this.connect("empty-token", verifiedHandler);
    }

    @Override
    public XcpControllerClient addMessageHandler(String topic, Handler<Message<? extends Notice>> handler) {
        messageHandlers.put(topic, handler);
        return this;
    }

    @Override
    public XcpControllerClient closeHandler(Handler<Void> closeHandler) {
        this.closeHandler = closeHandler;
        return this;
    }

    @Override
    public boolean connected() {
        return connectedToServer;
    }

    @Override
    public XcpControllerClient exceptionHandler(Handler<Throwable> handler) {
        exceptionHandler = handler;
        return this;
    }

    @Override
    public String nextStanzaId() {
        return stanzaIdBase + "#" + stanzaId++;
    }

    protected void handleStanza(Stanza stanza) {
        if (stanza instanceof IQ) {
            handleIQ((IQ) stanza);
        } else if (stanza instanceof Message) {
            handleMessage((Message<? extends Notice>) stanza);
        }
    }

    protected void handleIQ(IQ iq) {
        switch (iq.type()) {
            case ERROR:
            case RESULT:
                handleResultOrError(iq);
                break;

            case QUERY:
            default:
                logger.warn("handleIQ, stanza not supported: " + iq.type());
                break;
        }
    }

    protected void handleMessage(Message<? extends Notice> message) {
        Handler<Message<? extends Notice>> handler = messageHandlers.get(message.topic());
        if (handler != null) {
            handler.handle(message);
        } else {
            // controller client 为控制端，set message handler 接收消息应是必要的，如未设置应是异常情况，需日志警告.
            logger.warn(String.format("message handler for %s is not found", message.topic()));
        }

        // 客户端接收到事件，需要发送一个
//        this.send();
//        sendMessage(message);
    }

    protected void handleResultOrError(IQ resultOrError) {
        ResultHandler handler = resultHandlers.get(resultOrError.id());
        if (handler != null) {
            handler.handle(Future.succeededFuture(resultOrError));
            resultHandlers.remove(resultOrError.id());
        }
    }
}
