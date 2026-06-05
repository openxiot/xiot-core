package cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.ws;

import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.AbstractXcpControllerEndpoint;
import io.vertx.core.Vertx;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.http.WebSocketFrame;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;
import io.vertx.core.net.SocketAddress;

/**
 * xcp controller endpoint over websocket.
 *
 * @author malongbo
 */
public class XcpControllerEndpointWsImpl extends AbstractXcpControllerEndpoint {
    private static final Logger logger = LoggerFactory.getLogger(XcpControllerEndpointWsImpl.class .getSimpleName());
    private final ServerWebSocket socket;

    public XcpControllerEndpointWsImpl(
            Vertx vertx,
            ServerWebSocket socket,
            StanzaCodec stanzaCodec,
            String userId
    ) {
        super(logger, vertx, socket.remoteAddress().host() + ":" + socket.remoteAddress().port(), stanzaCodec, userId);

        this.socket = socket;
        this.socket.closeHandler(this::onClose);
        this.socket.exceptionHandler(this::onException);
        this.socket.endHandler(this::onEnd);
        this.socket.frameHandler(this::onReceive);
    }

    private void onReceive(WebSocketFrame frame) {
        if (!frame.isText()) {
            logger.error("recv: frame is not text");
        } else {
            logger.info("recv: " + frame.textData());

            try {
                super.onReceive(new JsonObject(frame.textData()));
            } catch (Exception e) {
                logger.error("recv exception: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @Override
    public void close() {
        synchronized (this.socket) {
            this.socket.close();
        }
    }

    @Override
    public SocketAddress remoteAddress() {
        return this.socket.remoteAddress();
    }


    @Override
    public SocketAddress localAddress() {
        return this.socket.localAddress();
    }


    @Override
    public boolean connected() {
        return !this.socket.isClosed();
    }

    @Override
    protected void write(Stanza stanza) {
        synchronized (writeLocker) {
            String text = stanzaCodec.encode(stanza).encode();
            logger.info("send: " + text);

            try {
                this.socket.writeFinalTextFrame(text);
            } catch (Exception e) {
                logger.error("send text frame failure, cause: " + e.getMessage());
            }
        }
    }
}
