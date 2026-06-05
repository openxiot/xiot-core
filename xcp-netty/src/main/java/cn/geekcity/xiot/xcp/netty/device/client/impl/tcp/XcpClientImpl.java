package cn.geekcity.xiot.xcp.netty.device.client.impl.tcp;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpBinaryCodecImpl;
import cn.geekcity.xiot.xcp.stanza.Stanza;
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
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientOptions;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientVerifierImpl;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import io.netty.util.Timer;
import io.netty.util.TimerTask;
import org.slf4j.Logger;

/**
 * @author ouyang
 */
public class XcpClientImpl implements XcpClient, XcpClientHandler {

    private static final String TAG = "XcpClientImpl";
    private final Logger logger;
    private final XcpFrameCodecType frameCodecType;
    private final String did;
    private final String type;
    private final XcpClientOptions options;
    private final XcpClientCipher cipher;

    private final EventLoopGroup loopGroup;
    private ChannelFuture f;
    private XcpCompletedHandler<Void> verifiedHandler;
    private XcpAsyncHandler<Void> closeHandler;
    private final Map<String, XcpAsyncHandler<IQQuery>> queryHandlers = new HashMap<>();
    private final Map<String, XcpCompletedHandler<IQResult>> resultHandlers = new HashMap<>();
    private final boolean verified = false;
    private boolean connected = false;
    private long messageId = 1;
    private final String messageIdBase = UUID.randomUUID().toString();
    private final Timer timer = new HashedWheelTimer();

    /**
     * construct client
     * @param logger logger
     * @param options options
     * @param productId productId
     * @param serialNumber serialNumber
     * @param type device type
     * @param cipher cipher
     * @param frameCodecType frame codec type
     */
    public XcpClientImpl(
            Logger logger,
            XcpClientOptions options,
            int productId,
            String serialNumber,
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
        this.frameCodecType = frameCodecType;
    }

    @Override
    public XcpClient connect(String host, int port, XcpCompletedHandler<Void> handler) {
        System.out.println("connect: " + host + ":" + port);
        verifiedHandler = handler;
        doConnect(host, port);
        return this;
    }

    private void doConnect(String host, int port) {
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(loopGroup);
        bootstrap.channel(NioSocketChannel.class);
        bootstrap.handler(new XcpClientInitializer(options, this));
        f = bootstrap.connect(host, port);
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
        System.out.println("addQueryHandler: " + method);
        queryHandlers.put(method, handler);
        return this;
    }

    @Override
    public XcpClient addMessageHandler(String topic, XcpAsyncHandler<Message<? extends Notice>> handler) {
        System.out.println("addMessageHandler: " + topic);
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
        return messageIdBase + "#"+ messageId++;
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
        stopPingTimer();
    }

    @Override
    public void handleStanza(Stanza stanza) {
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
                    System.out.println("invalid iq: " + iq.type());
                    break;
            }
        }
    }

    @Override
    public void handleDataFinished() {
        startPingTimer();
    }

    private void startPingTimer() {
        if (verified) {
            timer.stop();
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
        return null;
    }

    @Override
    public void codec(XcpBinaryCodec codec) {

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
        synchronized (this) {
            f.channel().writeAndFlush(stanza);
        }
    }

    private void startVerify(String version) {
        XcpClientVerifier verifier = new XcpClientVerifierImpl(this, frameCodecType, logger, version, cipher, this);
        verifier.start(new XcpCompletedHandler<XcpSessionKey>() {
            @Override
            public void onSucceeded(XcpSessionKey value) {
                XcpFrameCodecType type = value.getFrameCodecType();
                byte[] inKey = value.getServerToDevice();
                byte[] outKey = value.getDeviceToServer();
                ChannelPipeline pipeline = f.channel().pipeline();
                pipeline.addBefore("xcpEncoder", "binaryCodec", new XcpBinaryCodecImpl(type, inKey, outKey));
                verifiedHandler.onSucceeded(null);
            }

            @Override
            public void onFailed(IotError e) {
                System.out.println("verify failed: " + e.toString());
                verifiedHandler.onFailed(e);
                disconnect(null);
            }
        });
    }
}
