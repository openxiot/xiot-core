package cn.geekcity.xiot.xcp.netty.device.client.impl.ws;

import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientHandler;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.websocketx.*;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.CharsetUtil;
import org.json.JSONObject;
import org.slf4j.Logger;

import java.io.IOException;

/**
 * @author ouyang
 */
public class XcpClientWsHandler extends SimpleChannelInboundHandler<Object> {

    private static final String TAG = "XcpClientWsHandler";
    private final Logger logger;
    private final WebSocketClientHandshaker handshaker;
    private ChannelPromise handshakeFuture;
    private final XcpClientHandler handler;
    private final StanzaCodec stanzaCodec;

    /**
     * construct client handler
     * @param logger logger
     * @param handshaker handshaker
     * @param handler handler
     * @param stanzaCodec codec
     */
    public XcpClientWsHandler(
            Logger logger,
            WebSocketClientHandshaker handshaker,
            XcpClientHandler handler,
            StanzaCodec stanzaCodec
    ) {
        this.logger = logger;
        this.handshaker = handshaker;
        this.handler = handler;
        this.stanzaCodec = stanzaCodec;
    }

    /**
     * handshakeFuture
     * @return future
     */
    public ChannelFuture handshakeFuture() {
        return handshakeFuture;
    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) {
        handshakeFuture = ctx.newPromise();
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        logger.debug("channelActive");
        handshaker.handshake(ctx.channel());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        logger.debug("channelInactive");
        handler.onDisconnected();
    }

    @Override
    public void channelRead0(ChannelHandlerContext ctx, Object msg) {
        Channel ch = ctx.channel();
        if (!handshaker.isHandshakeComplete()) {
            try {
                handshaker.finishHandshake(ch, (FullHttpResponse) msg);
                logger.debug("WebSocket Client connected!");
                handler.onConnected();
                handshakeFuture.setSuccess();
            } catch (WebSocketHandshakeException e) {
                logger.debug("WebSocket Client failed to connect");
                handshakeFuture.setFailure(e);
            }
            return;
        }

        if (msg instanceof FullHttpResponse) {
            FullHttpResponse response = (FullHttpResponse) msg;
            throw new IllegalStateException(
                    "Unexpected FullHttpResponse (getStatus=" + response.status() +
                            ", content=" + response.content().toString(CharsetUtil.UTF_8) + ')');
        }

        WebSocketFrame frame = (WebSocketFrame) msg;
        if (frame instanceof BinaryWebSocketFrame) {
            handleBinaryFrame((BinaryWebSocketFrame) frame);
        } else if (frame instanceof TextWebSocketFrame) {
            handleTextFrame((TextWebSocketFrame) frame);
        } else if (frame instanceof PongWebSocketFrame) {
            logger.debug("WebSocket Client received pong");
        } else if (frame instanceof CloseWebSocketFrame) {
            logger.debug("WebSocket Client received closing");
            ch.close();
        }

        handler.handleDataFinished();
    }

    private void handleBinaryFrame(BinaryWebSocketFrame frame) {
        if (handler.codec() == null) {
            logger.debug("handleBinaryFrame binary codec is null");
            return;
        }

        ByteBuf in = frame.content();
        byte[] b = new byte[in.readableBytes()];
        in.readBytes(b);

        byte[] decrypted;

        try {
            decrypted = handler.codec().decrypt(b);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        try {
            String text = new String(decrypted).trim();
            logger.debug("recv binary frame: " + text);

            JSONObject o = new JSONObject(text);
            Stanza stanza = stanzaCodec.decode(o);
            handler.handleStanza(stanza);
        } catch (Exception e) {
            logger.error("handleBinaryFrame: " + e.getMessage());
        }
    }

    private void handleTextFrame(TextWebSocketFrame frame) {
        logger.debug("recv text message: " + frame.text());

        try {
            JSONObject o = new JSONObject(frame.text());
            Stanza stanza = stanzaCodec.decode(o);
            handler.handleStanza(stanza);
        } catch (Exception e) {
            logger.error("handleTextFrame: " + e.getMessage());
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        cause.printStackTrace();
        if (!handshakeFuture.isDone()) {
            handshakeFuture.setFailure(cause);
        }

        ctx.close();
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent e = (IdleStateEvent) evt;
            switch (e.state()) {
                case WRITER_IDLE:
                    logger.info("writer_idle");
                    break;

                case READER_IDLE:
                    logger.info("reader_idle");
                    ctx.close();
                    break;

                case ALL_IDLE:
                    logger.info("all_idle");
                    break;

                default:
                    logger.info("unknown idle state: " + e.state());
                    break;
            }
        }
    }
}
