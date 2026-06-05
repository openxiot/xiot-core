package cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.tcp;

import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.AbstractXcpControllerEndpoint;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.net.SocketAddress;
import io.vertx.core.net.impl.NetSocketImpl;

/**
 * xcp controller server endpoint over tcp.
 *
 * @author malongbo
 */
public class XcpControllerEndpointTcpImpl extends AbstractXcpControllerEndpoint {

    private static final Logger logger = LoggerFactory.getLogger(XcpControllerEndpointTcpImpl.class .getSimpleName());
    private final NetSocketImpl socket;

    public XcpControllerEndpointTcpImpl(Vertx vertx, NetSocketImpl socket, StanzaCodec stanzaCodec, String userId) {
        super(logger, vertx, socket.remoteAddress().host() + ":" + socket.remoteAddress().port(), stanzaCodec, userId);

        this.socket = socket;
        this.socket.closeHandler(this::onClose);
        this.socket.exceptionHandler(this::onException);
        this.socket.endHandler(this::onEnd);
        this.socket.handler(this::onReceive);

        synchronized (connectLocker) {
            this.connected = true;
        }
    }

    @Override
    public void close() {
        this.socket.close();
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
    protected void write(Stanza stanza) {
        synchronized (writeLocker) {
            String text = stanzaCodec.encode(stanza).encode();
            logger.info("write: " + text);

            try {
                this.socket.write(text);
            } catch (Exception e) {
                logger.error("send exception: " + e.getMessage());
            }
        }
    }

    private void onReceive(Buffer buffer) {
        try {
            logger.info("recv: " + buffer.toString());
            super.onReceive(buffer.toJsonObject());
        } catch (Exception e) {
            logger.error("recv exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
