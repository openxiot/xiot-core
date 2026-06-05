package cn.geekcity.xiot.xcp.netty.device.client.impl.ws;

import cn.geekcity.xiot.spec.constant.Constant;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.common.authentication.XcpSessionKey;
import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import cn.geekcity.xiot.xcp.netty.device.client.XcpClient;
import cn.geekcity.xiot.xcp.netty.device.client.XcpClientCipher;
import cn.geekcity.xiot.xcp.netty.device.client.XcpClientVerifier;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientHandler;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientVerifierImpl;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientOptions;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.websocketx.*;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import io.netty.util.Timer;
import io.netty.util.TimerTask;
import org.json.JSONObject;
import org.slf4j.Logger;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @author ouyang
 */
public class XcpClientWsImpl implements XcpClient, XcpClientHandler {

    private static final String TAG = "XcpClientWsImpl";
    private final String did;
    private final String type;
    private final XcpClientOptions options;
    private final XcpClientCipher cipher;
    private final StanzaCodec stanzaCodec;
    private final Logger logger;
    private final XcpFrameCodecType frameCodecType;
    private final EventLoopGroup loopGroup;
    private ChannelFuture f;
    private XcpCompletedHandler<Void> verifiedHandler;
    private XcpAsyncHandler<Void> closeHandler;
    private final Map<String, XcpAsyncHandler<IQQuery>> queryHandlers = new HashMap<>();
    private final Map<String, XcpCompletedHandler<IQResult>> resultHandlers = new HashMap<>();
    private final Map<String, XcpAsyncHandler<Message<? extends Notice>>> messageHandlers = new HashMap<>();
    private XcpBinaryCodec frameCodec;
    private boolean verified = false;
    private boolean connected = false;
    private long messageId = 1;
    private final String messageIdBase = UUID.randomUUID().toString();
    private Timer timer = new HashedWheelTimer();

    /**
     * construct client impl
     * @param logger logger
     * @param options options
     * @param serialNumber sn
     * @param productId productId
     * @param type device type
     * @param cipher cipher
     * @param frameCodecType codec type
     */
    public XcpClientWsImpl(
            Logger logger,
            XcpClientOptions options,
            String serialNumber,
            int productId,
            String type,
            XcpClientCipher cipher,
            XcpFrameCodecType frameCodecType
    ) {
        this.logger = logger;
        this.options = options;
        this.did = serialNumber + "@" + productId;
        this.type = type;
        this.cipher = cipher;
        this.loopGroup = new NioEventLoopGroup();
        this.stanzaCodec = new StanzaCodec();
        this.frameCodecType = frameCodecType;
    }

    @Override
    public XcpClient connect(String host, int port, XcpCompletedHandler<Void> handler) {
        verifiedHandler = handler;

        try {
            doConnect(host, port, Constant.ENDPOINT_URI);
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }

        return this;
    }

    private void doConnect(String host, int port, String path) throws URISyntaxException {
        logger.debug("connect: " + host + ":" + port + "/" + path);

        URI uri = new URI("ws", null, host, port, path, null, null);

        WebSocketClientHandshaker handshaker = WebSocketClientHandshakerFactory.newHandshaker(uri, WebSocketVersion.V13,
                null, true, new DefaultHttpHeaders());
        XcpClientWsHandler handler = new XcpClientWsHandler(logger, handshaker, this, stanzaCodec);

        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(loopGroup);
        bootstrap.channel(NioSocketChannel.class);
        bootstrap.handler(new XcpClientWsInitializer(options, handler));

        try {
            f = bootstrap.connect(host, port).sync();
        } catch (InterruptedException e) {
            e.printStackTrace();
            loopGroup.shutdownGracefully();
        }
    }

    @Override
    public XcpClient disconnect(final XcpCompletedHandler<Void> handler) {
        this.sendQuery(new Byebye.Query(this.nextId()), new XcpCompletedHandler<IQResult>() {

            @Override
            public void onSucceeded(IQResult value) {
                f.channel().close();

                if (handler != null) {
                    handler.onSucceeded(null);
                }
            }

            @Override
            public void onFailed(IotError e) {
                e.printStackTrace();

                if (handler != null) {
                    handler.onFailed(e);
                }
            }
        });

        return this;
    }

    @Override
    public XcpClient closeHandler(XcpAsyncHandler<Void> handler) {
        this.closeHandler = handler;
        return this;
    }

    @Override
    public XcpClient addQueryHandler(String method, XcpAsyncHandler<IQQuery> handler) {
        logger.debug("addQueryHandler: " + method);
        queryHandlers.put(method, handler);
        return this;
    }

    @Override
    public XcpClient addMessageHandler(String topic, XcpAsyncHandler<Message<? extends Notice>> handler) {
        logger.debug("addMessageHandler: " + topic);
        messageHandlers.put(topic, handler);
        return this;
    }

    @Override
    public XcpClient sendQuery(IQQuery query, XcpCompletedHandler<IQResult> handler) {
        this.write(query);
        resultHandlers.put(query.id(), handler);
        return this;
    }

    @Override
    public XcpClient sendResult(IQResult result) {
        this.write(result);
        return this;
    }

    @Override
    public XcpClient sendError(IQError error) {
        this.write(error);
        return this;
    }

    @Override
    public XcpClient sendMessage(Message<? extends Notice> message) {
        this.write(message);
        return this;
    }

    @Override
    public String nextId() {
        return messageIdBase + "#" + messageId++;
    }

    @Override
    public boolean connected() {
        return connected;
    }

    @Override
    public String did() {
        return did;
    }

    @Override
    public String type() {
        return type;
    }

    @Override
    public void onConnected() {
        connected = true;
        startVerify("1.0");
    }

    @Override
    public void onDisconnected() {
        connected = false;

        if (closeHandler != null) {
            closeHandler.handle(null);
        }

        stopPingTimer();
    }

    @Override
    public void handleDataFinished() {
        startPingTimer();
    }

    @Override
    public void handleStanza(Stanza stanza) {
        switch (stanza.stanzaType()) {
            case IQ:
                handleIQ(stanza);
                break;

            case MESSAGE:
                handleMessage(stanza);
                break;

            default:
                logger.debug("invalid stanza: " + stanza.stanzaType());
                break;
        }
    }

    private void handleIQ(Stanza stanza) {
        if (stanza instanceof IQ) {
            IQ iq = (IQ) stanza;

            switch (iq.type()) {
                case ERROR:
                    handle((IQError) iq);
                    break;

                case RESULT:
                    handle((IQResult) iq);
                    break;

                case QUERY:
                    handle((IQQuery) iq);
                    break;

                default:
                    logger.debug("invalid iq: " + iq.type());
                    break;
            }
        }
    }

    private void handleMessage(Stanza stanza) {
        if (stanza instanceof Message) {
            Message<? extends Notice> message = (Message<? extends Notice>) stanza;
            XcpAsyncHandler<Message<? extends Notice>> handler = messageHandlers.get(message.topic());
            if (handler != null) {
                handler.handle(message);
            } else {
                logger.error("message handler not found: " + message.topic());
            }
        }
    }

    private void startPingTimer() {
        if (verified) {
            timer.stop();
            timer = new HashedWheelTimer();
            timer.newTimeout(
                    new TimerTask() {
                        @Override
                        public void run(Timeout timeout) {
                            sendPing();
                        }
                    },
                    options.getIdleTimeSeconds() / 3 - 1,
                    TimeUnit.SECONDS);
        }
    }

    private void stopPingTimer() {
        timer.stop();
    }

    private void sendPing() {
        this.sendQuery(new Ping.Query(nextId()), new XcpCompletedHandler<IQResult>() {
            @Override
            public void onSucceeded(IQResult value) {
            }

            @Override
            public void onFailed(IotError e) {
                logger.debug("send ping failed: " + e.toString());
                f.channel().close();
            }
        });
    }

    @Override
    public XcpBinaryCodec codec() {
        return frameCodec;
    }

    @Override
    public void codec(XcpBinaryCodec codec) {
        this.frameCodec = codec;
    }

    private void handle(IQQuery query) {
        XcpAsyncHandler<IQQuery> handler = queryHandlers.get(query.method());
        if (handler != null) {
            handler.handle(query);
        } else {
            this.sendError(query.error(Status.INTERNAL_ERROR, "Query Handler not found"));
        }
    }

    private void handle(IQResult result) {
        XcpCompletedHandler<IQResult> handler = resultHandlers.get(result.id());
        if (handler != null) {
            handler.onSucceeded(result);
            resultHandlers.remove(result.id());
        }
    }

    private void handle(IQError error) {
        XcpCompletedHandler<IQResult> handler = resultHandlers.get(error.id());
        if (handler != null) {
            handler.onFailed(new IotError(error.status(), error.description()));
            resultHandlers.remove(error.id());
        }
    }

    private void write(Stanza stanza) {
        JSONObject o = stanzaCodec.encode(stanza);
        String text = o.toString();

        synchronized (this) {
            try {
                if (frameCodec == null) {
                    logger.debug("send text frame: " + text);
                    WebSocketFrame frame = new TextWebSocketFrame(text);
                    f.channel().writeAndFlush(frame);
                } else {
                    logger.debug("send binary frame: " + text);
                    byte[] out = frameCodec.encrypt(text.getBytes());
                    WebSocketFrame frame = new BinaryWebSocketFrame(Unpooled.copiedBuffer(out));
                    f.channel().writeAndFlush(frame);
                }
            } catch (Exception e) {
                e.printStackTrace();
                logger.debug("send failed, exception: " + e);
            }
        }
    }

    private void startVerify(String version) {
        XcpClientVerifier verifier = new XcpClientVerifierImpl(this, frameCodecType, logger, version, cipher, this);
        verifier.start(new XcpCompletedHandler<XcpSessionKey>() {
            @Override
            public void onSucceeded(XcpSessionKey value) {
                verified = true;
                verifiedHandler.onSucceeded(null);
            }

            @Override
            public void onFailed(IotError e) {
                logger.debug("verify failed: " + e.toString());
                verified = false;
                verifiedHandler.onFailed(e);
                disconnect(null);
            }
        });
    }
}
