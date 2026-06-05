package cn.geekcity.xiot.xcp.netty.device.server.impl.ws;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.xid.PropertyID;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import cn.geekcity.xiot.xcp.common.authentication.codec.impl.WebSocketBinaryFrameCodec;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncBiHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.netty.device.server.XcpDeviceFactory;
import cn.geekcity.xiot.xcp.netty.device.server.XcpEndpoint;
import cn.geekcity.xiot.xcp.netty.device.server.XcpEndpointVerifier;
import cn.geekcity.xiot.xcp.netty.device.server.XcpServerCipher;
import cn.geekcity.xiot.xcp.netty.device.server.impl.XcpEndpointVerifierImpl;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetChildren;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.*;
import org.json.JSONObject;

import java.io.IOException;
import java.net.SocketAddress;
import java.util.*;

/**
 * @author ouyang
 */
public class XcpEndpointWsImpl implements XcpEndpoint {

    private final ChannelHandlerContext ctx;
    private final XcpDeviceFactory factory;
    private final StanzaCodec messageCodec;

    private XcpAsyncHandler<XcpEndpoint> activeHandler;
    private XcpAsyncHandler<XcpEndpoint> inactiveHandler;
    private XcpAsyncHandler<DeviceImage> onlineHandler;
    private XcpAsyncHandler<DeviceImage> offlineHandler;
    private XcpAsyncBiHandler<DeviceImage, List<DeviceImage>> childrenAddedHandler;
    private XcpAsyncBiHandler<DeviceImage, List<DeviceImage>> childrenRemovedHandler;
    private XcpAsyncBiHandler<DeviceImage, List<PropertyOperation>> propertiesHandler;
    private XcpAsyncBiHandler<DeviceImage, EventOperation> eventHandler;
    private final XcpEndpointVerifier verifier;
    private XcpBinaryCodec frameCodec;
    private DeviceImage device;
    private String did;

    private final Map<String, XcpAsyncHandler<IQQuery>> queryHandlers = new HashMap<>();
    private final Map<String, XcpCompletedHandler<IQResult>> resultHandlers = new HashMap<>();
    private final String messageIdBase = UUID.randomUUID().toString();
    private long messageId = 1;
    private boolean closed = false;
    private boolean verified = false;

    /**
     * construct endpoint
     * @param ctx channel context
     * @param factory device factory
     * @param cipher server cipher
     * @param stanzaCodec codec for stanza
     */
    public XcpEndpointWsImpl(ChannelHandlerContext ctx,
                             XcpDeviceFactory factory,
                             XcpServerCipher cipher,
                             StanzaCodec stanzaCodec) {
        this.ctx = ctx;
        this.factory = factory;
        this.verifier = new XcpEndpointVerifierImpl(cipher);
        this.messageCodec = stanzaCodec;

        this.addQueryHandler(Initialize.METHOD, new XcpAsyncHandler<IQQuery>() {
            @Override
            public void handle(IQQuery value) {
                onInitialize(value);
            }
        });
        this.addQueryHandler(Byebye.METHOD, new XcpAsyncHandler<IQQuery>() {
            @Override
            public void handle(IQQuery value) {
                onByebye(value);
            }
        });
        this.addQueryHandler(VerifyStart.METHOD, new XcpAsyncHandler<IQQuery>() {
            @Override
            public void handle(IQQuery value) {
                onVerifyStart(value);
            }
        });
        this.addQueryHandler(VerifyFinish.METHOD, new XcpAsyncHandler<IQQuery>() {
            @Override
            public void handle(IQQuery value) {
                onVerifyFinish(value);
            }
        });
        this.addQueryHandler(Ping.METHOD, new XcpAsyncHandler<IQQuery>() {
            @Override
            public void handle(IQQuery value) {
                onPing(value);
            }
        });
    }

    @Override
    public void onRecv(WebSocketFrame frame) {
        Channel ch = ctx.channel();

        if (frame instanceof BinaryWebSocketFrame) {
            handleBinaryFrame((BinaryWebSocketFrame) frame);
        } else if (frame instanceof TextWebSocketFrame) {
            handleTextFrame((TextWebSocketFrame) frame);
        } else if (frame instanceof PingWebSocketFrame) {
            System.out.println("WebSocket Server received ping");
            handlePingFrame((PingWebSocketFrame) frame);
        } else if (frame instanceof CloseWebSocketFrame) {
            System.out.println("WebSocket Server received closing");
            ch.close();
        }
    }

    private void handleBinaryFrame(BinaryWebSocketFrame frame) {
        if (frameCodec == null) {
            System.out.println("handleBinaryFrame binary codec is null");
            return;
        }

        ByteBuf in = frame.content();
        byte[] b = new byte[in.readableBytes()];
        in.readBytes(b);

        byte[] decrypted;

        try {
            decrypted = frameCodec.decrypt(b);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        String text = new String(decrypted);
        System.out.println("recv binary frame: " + text);
        JSONObject o = new JSONObject(text);
        Stanza message = messageCodec.decode(o);
        handleMessage(message);
    }

    private void handleTextFrame(TextWebSocketFrame frame) {
        System.out.println("recv text message: " + frame.text());
        JSONObject o = new JSONObject(frame.text());
        Stanza message = messageCodec.decode(o);
        handleMessage(message);
    }

    private void handlePingFrame(PingWebSocketFrame frame) {
        ctx.writeAndFlush(new PongWebSocketFrame());
    }

    private void handleMessage(Stanza stanza) {
        if (stanza instanceof IQ) {
            IQ iq = (IQ) stanza;

            System.out.println("handleIQ: " + iq.id());

            switch (iq.type()) {
                case QUERY:
                    handle((IQQuery) iq);
                    break;

                case RESULT:
                    handle((IQResult) iq);
                    break;

                case ERROR:
                    handle((IQError) iq);
                    break;

                default:
                    System.out.println("invalid message: " + iq.type());
                    break;
            }
        }
    }

    @Override
    public void close() {
        synchronized (this.ctx) {
            this.ctx.close();
            this.cleanup();
            this.inactiveHandler.handle(this);
        }
    }

    @Override
    public String nextId() {
        return messageIdBase + "#" + messageId++;
    }

    @Override
    public String deviceId() {
        return device.did();
    }

    @Override
    public DeviceImage device() {
        return device;
    }

    @Override
    public SocketAddress remoteAddress() {
        synchronized (this.ctx) {
            return this.ctx.channel().remoteAddress();
        }
    }

    @Override
    public SocketAddress localAddress() {
        synchronized (this.ctx) {
            return this.ctx.channel().localAddress();
        }
    }

    @Override
    public boolean connected() {
        return (!closed);
    }

    @Override
    public XcpEndpoint disconnectHandler(XcpCompletedHandler<Void> handler) {
        return this;
    }

    @Override
    public XcpEndpoint exceptionHandler(XcpAsyncHandler<Throwable> handler) {
        return this;
    }

    @Override
    public XcpEndpoint activeHandler(XcpAsyncHandler<XcpEndpoint> handler) {
        this.activeHandler = handler;
        return this;
    }

    @Override
    public XcpEndpoint inactiveHandler(XcpAsyncHandler<XcpEndpoint> handler) {
        this.inactiveHandler = handler;
        return this;
    }

    @Override
    public XcpEndpoint onlineHandler(XcpAsyncHandler<DeviceImage> handler) {
        this.onlineHandler = handler;
        return this;
    }

    @Override
    public XcpEndpoint offlineHandler(XcpAsyncHandler<DeviceImage> handler) {
        this.offlineHandler = handler;
        return this;
    }

    @Override
    public XcpEndpoint childrenAddedHandler(XcpAsyncBiHandler<DeviceImage, List<DeviceImage>> handler) {
        this.childrenAddedHandler = handler;
        return this;
    }

    @Override
    public XcpEndpoint childrenRemovedHandler(XcpAsyncBiHandler<DeviceImage, List<DeviceImage>> handler) {
        this.childrenRemovedHandler = handler;
        return this;
    }

    @Override
    public XcpEndpoint propertiesHandler(XcpAsyncBiHandler<DeviceImage, List<PropertyOperation>> handler) {
        this.propertiesHandler = handler;
        return this;
    }

    @Override
    public XcpEndpoint eventHandler(XcpAsyncBiHandler<DeviceImage, EventOperation> handler) {
        this.eventHandler = handler;
        return this;
    }

    @Override
    public XcpEndpoint addQueryHandler(String method, XcpAsyncHandler<IQQuery> handler) {
        this.queryHandlers.put(method, handler);
        return this;
    }

    @Override
    public XcpEndpoint sendQuery(IQQuery query, XcpCompletedHandler<IQResult> handler) {
        this.checkVerified();
        resultHandlers.put(query.id(), handler);
        this.write(query);
        return this;
    }

    @Override
    public XcpEndpoint sendResult(IQResult result) {
        this.checkVerified();
        this.write(result);
        return this;
    }

    @Override
    public XcpEndpoint sendError(IQError error) {
        this.checkVerified();
        this.write(error);
        return this;
    }

    @Override
    public XcpEndpoint execute(IQQuery query, XcpCompletedHandler<IQResult> handler) {
        if (query instanceof GetProperties.Query) {
            doGetProperties((GetProperties.Query) query, handler);
            return this;
        }

        if (query instanceof SetProperties.Query) {
            doSetProperties((SetProperties.Query) query, handler);
            return this;
        }

        if (query instanceof InvokeActions.Query) {
            doInvokeActions((InvokeActions.Query) query, handler);
            return this;
        }

        handler.onFailed(new IotError(Status.INTERNAL_ERROR, "not supported"));
        return this;
    }
    
    private void handle(IQQuery query) {
        System.out.println("handleQuery: " + query.method());

        XcpAsyncHandler<IQQuery> handler = queryHandlers.get(query.method());
        if (handler != null) {
            handler.handle(query);
        } else {
            System.out.println("Query Handler not found: " + query.method());
            this.sendError(query.error(Status.INTERNAL_ERROR, "Query Handler not found"));
        }
    }

    private void handle(IQResult result) {
        System.out.println("handleResult: " + result.id() + result.method());

        XcpCompletedHandler<IQResult> handler = resultHandlers.get(result.id());
        if (handler != null) {
            handler.onSucceeded(result);
            resultHandlers.remove(result.id());
        } else {
            System.out.println("Result Handler not found: " + result.id());
        }
    }

    private void handle(IQError error) {
        XcpCompletedHandler<IQResult> handler = resultHandlers.get(error.id());
        if (handler != null) {
            handler.onFailed(new IotError(error.status(), error.description()));
            resultHandlers.remove(error.id());
        } else {
            System.out.println("Error Handler not found: " + error.id());
        }
    }

    private void onInitialize(IQQuery query) {
        try {
            this.write(verifier.handle((Initialize.Query) query));
        } catch (IotError e) {
            this.write(query.error(e.status(), e.description()));
            this.close();
        }
    }

    private void onVerifyStart(IQQuery query) {
        try {
            this.write(verifier.handle((VerifyStart.Query) query));
        } catch (IotError e) {
            this.write(query.error(e.status(), e.description()));
            this.close();
        }
    }

    private void onVerifyFinish(final IQQuery query) {
        try {
            onVerifyFinishSucceed(verifier.handle((VerifyFinish.Query) query));
        } catch (IotError e) {
            e.printStackTrace();
            onVerifyFinishFailed(query, e);
        }
    }

    private void onVerifyFinishSucceed(VerifyFinish.Result result) {
        this.write(result);

        this.verified = true;

        XcpFrameCodecType frameCodecType = verifier.getSessionKey().getFrameCodecType();
        if (frameCodecType != XcpFrameCodecType.NOT_CRYPT) {
            byte[] inKey = verifier.getSessionKey().getDeviceToServer();
            byte[] outKey = verifier.getSessionKey().getServerToDevice();
            frameCodec = new WebSocketBinaryFrameCodec(frameCodecType, inKey, outKey);
        }

        this.did = verifier.getDeviceId();
        this.prepareActive(verifier.getDeviceId(), verifier.getSummary());
    }

    private void onVerifyFinishFailed(IQQuery query, IotError e) {
        System.out.println("onVerifyFinished Exception: " + e.status() + e.description());
        this.write(query.error(e.status(), e.description()));
        this.close();
    }

    private void onByebye(IQQuery query) {
        Byebye.Query q = (Byebye.Query) query;
        this.write(q.result());
        this.close();
    }

    private void onPing(IQQuery query) {
        Ping.Query q = (Ping.Query) query;
        sendResult(q.result());
    }

    private void onEventOccurred(IQQuery query) {
//        EventOccurred.Query q = (EventOccurred.Query) query;
//        device.tryEventOccurred(q.operation());
//
//        if (q.operation().isNotError()) {
//            eventHandler.handle(device, q.operation());
//            this.sendResult(q.result());
//        } else{
//            this.sendError(q.error());
//        }
    }

    private void onPropertiesChanged(IQQuery query) {
//        PropertiesChanged.Query q = (PropertiesChanged.Query) query;
//        device.onPropertiesChanged(q.properties());
//        this.sendResult(q.result());
//
//        List<PropertyOperation> changed = new ArrayList<>();
//        for (PropertyOperation p : q.properties()) {
//            if (p.status() == 0) {
//                changed.add(p);
//            }
//        }
//
//        if (changed.size() > 0) {
//            propertiesHandler.handle(device, changed);
//        }
    }

    private void onChildrenAdded(IQQuery query) {
//        ChildrenAdded.Query q = (ChildrenAdded.Query) query;
//
//        factory.newInstances(device.did(), q.children(), new XcpCompletedHandler<List<DeviceImage>>() {
//            @Override
//            public void onSucceed(List<DeviceImage> value) {
//                saveChildren(value);
//                doGetChildrenProperties(value);
//            }
//
//            @Override
//            public void onFailed(XcpException e) {
//                System.out.println("onChildrenAdded failed: " + e.toString());
//            }
//        });
//
//        this.sendResult(q.result());
    }

    private void onChildrenRemoved(IQQuery query) {
//        ChildrenRemoved.Query q = (ChildrenRemoved.Query) query;
//
//        List<DeviceImage> children = new ArrayList<>();
//
//        for (String did : q.children()) {
//            DeviceImage child = device.children().get(did);
//            if (child != null) {
//                device.removeChild(did);
//                children.add(child);
//            }
//        }
//
//        this.childrenRemovedHandler.handle(device, children);
//
//        for (DeviceImage child : children) {
//            offlineHandler.handle(child);
//        }
//
//        this.sendResult(q.result());
    }

    private void write(IQ message) {
        JSONObject o = messageCodec.encode(message);
        String text = o.toString();

        synchronized (this.ctx) {
            this.checkClosed();
            try {
                if (frameCodec == null) {
                    System.out.println("send text frame: " + text);
                    WebSocketFrame frame = new TextWebSocketFrame(text);
                    this.ctx.channel().writeAndFlush(frame);
                } else {
                    System.out.println("send binary frame: " + text);
                    byte[] out = frameCodec.encrypt(text.getBytes());
                    WebSocketFrame frame = new BinaryWebSocketFrame(Unpooled.copiedBuffer(out));
                    this.ctx.channel().writeAndFlush(frame);
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("send failed, exception: " + e);
            }
        }
    }

    private void cleanup() {
        if (device != null) {
            device.summary().online(false);
            for (Map.Entry<String, DeviceImage> e : device.children().entrySet()) {
                e.getValue().online(false);
            }
        }

        this.closed = true;
        this.verified = false;
    }

    private void checkClosed() {
        if (this.closed) {
            throw new IllegalStateException("XCP endpoint is closed");
        }
    }

    private void checkVerified() {
        if (! this.verified) {
            throw new IllegalStateException("Connection not verified yet");
        }
    }

    private void doGetProperties(GetProperties.Query query, final XcpCompletedHandler<IQResult> handler) {
//        System.out.println("doGetProperties: " + query.id());
//
//        device.tryRead(query.properties());
//
//        final List<PropertyOperation> failProperties = new ArrayList<>();
//        for (PropertyOperation p : query.properties()) {
//            if (p.status() != 0) {
//                failProperties.add(p);
//            }
//        }
//
//        if (query.properties().size() == failProperties.size()) {
//            handler.onSucceed(query.result());
//            return;
//        }
//
//        this.sendQuery(query, new XcpCompletedHandler<IQResult>() {
//            @Override
//            public void onSucceed(IQResult value) {
//                GetProperties.Result result = (GetProperties.Result) value;
//                result.properties().addAll(failProperties);
//                handler.onSucceed(result);
//            }
//
//            @Override
//            public void onFailed(XcpException e) {
//                handler.onFailed(e);
//            }
//        });
    }

    private void doSetProperties(final SetProperties.Query query, final XcpCompletedHandler<IQResult> handler) {
//        System.out.println("doSetProperties: " + query.id());
//
//        device.tryWrite(query.properties(), false);
//
//        final List<PropertyOperation> failProperties = new ArrayList<>();
//        for (PropertyOperation p : query.properties()) {
//            if (p.status() != 0) {
//                failProperties.add(p);
//            }
//        }
//
//        if (query.properties().size() == failProperties.size()) {
//            handler.onSucceed(query.result());
//            return;
//        }
//
//        this.sendQuery(query, new XcpCompletedHandler<IQResult>() {
//            @Override
//            public void onSucceed(IQResult value) {
//                System.out.println("doSetProperties succeeded: " + query.id());
//                SetProperties.Result result = (SetProperties.Result) value;
//                result.properties().addAll(failProperties);
//                handler.onSucceed(result);
//            }
//
//            @Override
//            public void onFailed(XcpException e) {
//                System.out.println("doSetProperties failed: " + query.id());
//                handler.onFailed(e);
//            }
//        });
    }

    private void doInvokeActions(final InvokeActions.Query query, final XcpCompletedHandler<IQResult> handler) {
//        System.out.println("doInvokeActions: " +query.id());
//
//        device.tryInvoke(query.actions());
//
//        final List<ActionOperation> failActions = new ArrayList<>();
//        for (ActionOperation action : query.actions()) {
//            if (action.status() != 0) {
//                failActions.add(action);
//            }
//        }
//
//        if (query.actions().size() == failActions.size()) {
//            handler.onSucceed(query.result());
//            return;
//        }
//
//        this.sendQuery(query, new XcpCompletedHandler<IQResult>() {
//            @Override
//            public void onSucceed(IQResult value) {
//                System.out.println("doInvokeActions succeeded: {}" + query.id());
//                InvokeActions.Result result = (InvokeActions.Result) value;
//                result.actions().addAll(failActions);
//                handler.onSucceed(result);
//            }
//
//            @Override
//            public void onFailed(XcpException e) {
//                System.out.println("doInvokeActions failed: " + query.id());
//                handler.onFailed(e);
//            }
//        });
    }

    private void prepareActive(String did, Summary summary) {
//        factory.newInstance(did, summary, new XcpCompletedHandler<DeviceImage>() {
//            @Override
//            public void onSucceed(DeviceImage value) {
//                continueActive(value);
//            }
//
//            @Override
//            public void onFailed(XcpException e) {
//                System.out.println("active failed: " + e.toString());
//                close();
//            }
//        });
    }

    private void continueActive(DeviceImage device) {
//        this.device = device;
//
//        if (XcpUtils.isBridge(device.summary().type().name())) {
//            getProperties(device, new XcpCompletedHandler<DeviceImage>() {
//                @Override
//                public void onSucceed(DeviceImage value) {
//                    doActiveBridge(value);
//                }
//
//                @Override
//                public void onFailed(XcpException e) {
//                    System.out.println("active bridge failed: " + e);
//                    close();
//                }
//            });
//        } else {
//            getProperties(device, new XcpCompletedHandler<DeviceImage>() {
//                @Override
//                public void onSucceed(DeviceImage value) {
//                    activeDevice(value);
//                }
//
//                @Override
//                public void onFailed(XcpException e) {
//                    System.out.println("active bridge failed: " + e);
//                    close();
//                }
//            });
//        }
    }

    private void doActiveBridge(DeviceImage device) {
        activeBridge(device);

        getChildren(device, new XcpCompletedHandler<List<Device>>() {
            @Override
            public void onSucceeded(List<Device> value) {
                doNewInstances(value);
            }

            @Override
            public void onFailed(IotError e) {
                System.out.println("doActiveBridge failed: " + e);
                close();
            }
        });
    }

    private void doNewInstances(List<Device> children) {
        factory.newInstances(device.did(), children, new XcpCompletedHandler<List<DeviceImage>>() {
            @Override
            public void onSucceeded(List<DeviceImage> value) {
                saveChildren(value);
                doGetChildrenProperties(value);
            }

            @Override
            public void onFailed(IotError e) {
                System.out.println("doNewInstances failed: " + e);
                close();
            }
        });
    }

    private void activeDevice(DeviceImage device) {
//        this.addQueryHandler(PropertiesChanged.METHOD, new XcpAsyncHandler<IQQuery>() {
//            @Override
//            public void handle(IQQuery value) {
//                onPropertiesChanged(value);
//            }
//        });
//        this.addQueryHandler(EventOccurred.METHOD, new XcpAsyncHandler<IQQuery>() {
//            @Override
//            public void handle(IQQuery value) {
//                onEventOccurred(value);
//            }
//        });
//        this.activeHandler.handle(this);
//        this.onlineHandler.handle(this.device);
    }

    private void activeBridge(DeviceImage device) {
//        this.addQueryHandler(ChildrenAdded.METHOD, new XcpAsyncHandler<IQQuery>() {
//            @Override
//            public void handle(IQQuery value) {
//                onChildrenAdded(value);
//            }
//        });
//        this.addQueryHandler(ChildrenRemoved.METHOD, new XcpAsyncHandler<IQQuery>() {
//            @Override
//            public void handle(IQQuery value) {
//                onChildrenRemoved(value);
//            }
//        });
//        this.activeDevice(device);
    }

    private List<DeviceImage> saveChildren(List<DeviceImage> children) {
        for (DeviceImage child : children) {
            this.device.children().put(child.did(), child);
        }

        return children;
    }

    private void doGetChildrenProperties(List<DeviceImage> children) {
        getChildrenProperties(children, new XcpCompletedHandler<List<DeviceImage>>() {
            @Override
            public void onSucceeded(List<DeviceImage> value) {
//                addQueryHandler(PropertiesChanged.METHOD, this::onPropertiesChanged);
//                addQueryHandler(EventOccurred.METHOD, this::onEventOccurred);
                childrenAddedHandler.handle(device, value);
                for (DeviceImage child : value) {
                    onlineHandler.handle(child);
                }
            }

            @Override
            public void onFailed(IotError e) {
                close();
            }
        });
    }

    private void getChildrenProperties(final List<DeviceImage> children, final XcpCompletedHandler<List<DeviceImage>> handler) {
        List<PropertyOperation> properties = new ArrayList<>();

        for (DeviceImage child : children) {
            for (Service s : child.services().values()) {
                for (Property p : s.properties().values()) {
                    if (p.readable()) {
                        properties.add(new PropertyOperation(new PropertyID(child.did(), s.iid(), p.iid())));
                    }
                }
            }
        }

        this.sendQuery(new GetProperties.Query(nextId(), properties), new XcpCompletedHandler<IQResult>() {
            @Override
            public void onSucceeded(IQResult value) {
                Map<String, List<PropertyOperation>> results = new HashMap<>();

                for (PropertyOperation p : ((GetProperties.Result) value).properties()) {
                    List<PropertyOperation> result = results.get(p.did());
                    if (result == null) {
                        result = new ArrayList<>();
                        results.put(p.did(), result);
                    }

                    result.add(p);
                }

                for (DeviceImage child : children) {
                    List<PropertyOperation> result = results.get(child.did());
                    if (result != null) {
                        child.onGetProperties(result);
                    }
                }

                handler.onSucceeded(children);
            }

            @Override
            public void onFailed(IotError e) {
                handler.onFailed(e);
            }
        });
    }

    private void getChildren(DeviceImage device, final XcpCompletedHandler<List<Device>> handler) {
        this.sendQuery(new GetChildren.Query(nextId(), device.did()), new XcpCompletedHandler<IQResult>() {
            @Override
            public void onSucceeded(IQResult value) {
                List<Device> children = ((GetChildren.Result) value).children();
                handler.onSucceeded(children);
            }

            @Override
            public void onFailed(IotError e) {
                handler.onFailed(e);
            }
        });
    }

    private void getProperties(final DeviceImage device, final XcpCompletedHandler<DeviceImage> handler) {
        List<PropertyOperation> properties = new ArrayList<>();

        for (Service s : device.services().values()) {
            for (Property p : s.properties().values()) {
                if (p.readable()) {
                    properties.add(new PropertyOperation(new PropertyID(device.did(), s.iid(), p.iid())));
                }
            }
        }

        GetProperties.Query query = new GetProperties.Query(nextId(), properties);

        this.sendQuery(query, new XcpCompletedHandler<IQResult>() {
            @Override
            public void onSucceeded(IQResult value) {
                device.onGetProperties( ((GetProperties.Result) value).properties());
                handler.onSucceeded(device);
            }

            @Override
            public void onFailed(IotError e) {
                handler.onFailed(e);
            }
        });
    }
}
