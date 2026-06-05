package cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl.ws;

import cn.geekcity.xiot.spec.error.HttpError;
import cn.geekcity.xiot.spec.codec.vertx.image.DeviceImageCodec;
import cn.geekcity.xiot.spec.constant.Constant;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.device.impl.*;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.utils.future.FutureMerger;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.*;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetChildren;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.EventOccurred;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.PropertiesChanged;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.AddOwner;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.GetOwners;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.RemoveOwner;
import cn.geekcity.xiot.xcp.vertx.common.ResultHandler;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import cn.geekcity.xiot.xcp.vertx.common.device.DeviceAccessProtocol;
import cn.geekcity.xiot.xcp.vertx.common.device.server.*;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.codec.impl.WebSocketBinaryFrameCodec;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.GetAccessKey;
import cn.geekcity.xiot.xcp.stanza.iq.device.key.SetAccessKey;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.stanza.message.device.DeviceMessage;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpDeviceEndpointVerifier;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpDeviceServerCipher;
import io.netty.util.internal.StringUtil;
import io.vertx.core.*;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.buffer.impl.BufferImpl;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.http.WebSocketFrame;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.JsonObject;
import io.vertx.core.net.SocketAddress;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public class XcpDeviceEndpointWsImpl implements XcpDeviceEndpoint {

    private static final Logger logger = LoggerFactory.getLogger(XcpDeviceEndpointWsImpl.class.getSimpleName());
    private static final int DEFAULT_QUERY_TIMEOUT_MS = 3 * 1000;
    private final Vertx vertx;
    private String id;
    private final ServerWebSocket socket;
    private final String remoteAddress;
    private final XcpDeviceFactory factory;
    private final StanzaCodec stanzaCodec;
    private final XcpDeviceEndpointHandler handler;
    private final XcpDeviceEndpointVerifier verifier;
    private final XcpAccessKey accessKey;
    private final XcpOwnership ownership;
    private XcpBinaryCodec frameCodec;
    private DeviceImage root;
    private final Map<String, Handler<IQQuery>> queryHandlers = new HashMap<>();
    private final Map<String, ResultHandler> resultHandlers = new HashMap<>();
    private final Map<String, Handler<Message<? extends Notice>>> messageHandlers = new HashMap<>();
    private long stanzaId = 1;
    private boolean verified = false;

    public XcpDeviceEndpointWsImpl(
            Vertx vertx,
            ServerWebSocket socket,
            XcpDeviceServerCipher cipher,
            XcpDeviceFactory factory,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            StanzaCodec stanzaCodec,
            XcpDeviceEndpointHandler handler
    ) {
        this.vertx = vertx;
        this.id = socket.textHandlerID();
        this.socket = socket;
        this.remoteAddress = getRemoteAddress(socket);
        this.socket.endHandler(this::onEnd);
        this.socket.closeHandler(this::onClose);
        this.socket.frameHandler(this::onRecv);
        this.verifier = XcpDeviceEndpointVerifier.create(cipher);
        this.factory = factory;
        this.accessKey = accessKey;
        this.ownership = ownership;
        this.stanzaCodec = stanzaCodec;
        this.handler = handler;
        this.addQueryHandler(Initialize.METHOD, this::onInitialize);
        this.addQueryHandler(VerifyStart.METHOD, this::onVerifyStart);
        this.addQueryHandler(VerifyFinish.METHOD, this::onVerifyFinish);
        this.addQueryHandler(GetAccessKey.METHOD, this::onGetAccessKey);
        this.addQueryHandler(SetAccessKey.METHOD, this::onSetAccessKey);
        this.addQueryHandler(GetOwners.METHOD, this::onGetOwners);
        this.addQueryHandler(AddOwner.METHOD, this::onAddOwner);
        this.addQueryHandler(RemoveOwner.METHOD, this::onRemoveOwner);
        this.addQueryHandler(PropertiesChanged.METHOD, this::onPropertiesChanged);
        this.addQueryHandler(EventOccurred.METHOD, this::onEventOccurred);
        this.addQueryHandler(Byebye.METHOD, this::onByebye);
        this.addQueryHandler(Ping.METHOD, this::onPing);
    }

    private String getRemoteAddress(ServerWebSocket socket) {
        String remoteAddress = socket.headers().get("ali-cdn-real-ip");

        if (!StringUtil.isNullOrEmpty(remoteAddress)) {
            return remoteAddress;
        }

        remoteAddress = socket.headers().get("X-Forwarded-For");

        if (StringUtil.isNullOrEmpty(remoteAddress)) {
            return "";
        }

        String[] addresses = remoteAddress.split(",");
        if (addresses.length > 1) {
            remoteAddress = addresses[0];
        }

        return remoteAddress;
    }

    @Override
    public void close() {
        this.socket.close();
        this.cleanup();
        this.handler.onInactive(this);
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public boolean connected() {
        return (! this.socket.isClosed());
    }

    @Override
    public String protocol() {
        return DeviceAccessProtocol.XCP_OVER_WEBSOCKET;
    }

    @Override
    public String nextStanzaId() {
        return this.id + "#" + stanzaId++;
    }

    @Override
    public String deviceId() {
        return root.did();
    }

    @Override
    public DeviceImage root() {
        return root;
    }

    @Override
    public XcpDeviceEndpoint disconnectHandler(Handler<Void> handler) {
        return this;
    }

    @Override
    public XcpDeviceEndpoint exceptionHandler(Handler<Throwable> handler) {
        return this;
    }

    @Override
    public SocketAddress localAddress() {
        return socket.localAddress();
    }

    @Override
    public SocketAddress remoteAddress() {
        return socket.remoteAddress();
    }

    @Override
    public XcpDeviceEndpoint addQueryHandler(String method, Handler<IQQuery> handler) {
        queryHandlers.put(method, handler);
        return this;
    }

    @Override
    public XcpDeviceEndpoint addMessageHandler(String topic, Handler<Message<? extends Notice>> handler) {
        messageHandlers.put(topic, handler);
        return this;
    }

    @Override
    public XcpDeviceEndpoint send(IQQuery query, Handler<AsyncResult<IQ>> handler) {
        return this.send(query, handler, DEFAULT_QUERY_TIMEOUT_MS);
    }

    @Override
    public XcpDeviceEndpoint send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeoutMS) {
        this.checkVerified();
        resultHandlers.put(query.id(), new ResultHandler(vertx, logger, query.id(), handler, timeoutMS, resultHandlers::remove));
        this.write(query);
        return this;
    }

    @Override
    public XcpDeviceEndpoint send(IQResult result) {
        this.checkVerified();
        this.write(result);
        return this;
    }

    @Override
    public XcpDeviceEndpoint send(IQError error) {
        this.checkVerified();
        this.write(error);
        return this;
    }

    @Override
    public XcpDeviceEndpoint send(Message<? extends Notice> message) {
        this.checkVerified();
        this.write(message);
        return this;
    }

    @Override
    public Future<List<PropertyOperation>> getProperties(String stanzaId, List<PropertyOperation> properties) {
        Promise<List<PropertyOperation>> promise = Promise.promise();

        root.tryRead(properties);

        List<PropertyOperation> normalProperties = new ArrayList<>();

        for (PropertyOperation property : properties) {
            if (property.isNotError()) {
                normalProperties.add(property);
            }
        }

        if (normalProperties.isEmpty()) {
            promise.complete(properties);
        } else {
            GetProperties.Query query = new GetProperties.Query(stanzaId, normalProperties);
            this.send(query, ar -> {
                if (ar.succeeded()) {
                    Map<String, PropertyOperation> results = ((GetProperties.Result) ar.result()).properties().stream()
                            .collect(Collectors.toMap((x -> x.pid().toString()), Function.identity()));

                    for (PropertyOperation p : normalProperties) {
                        PropertyOperation result = results.get(p.pid().toString());
                        if (result != null) {
                            p.status(result.status());
                            p.description(result.description());
                            p.value(result.value());
                        } else {
                            p.status(Status.INTERNAL_ERROR);
                            p.description("response not contains property" );
                        }
                    }

                    promise.complete(properties);
                } else {
                    promise.fail(ar.cause());
                }
            });
        }

        return promise.future();
    }

    @Override
    public Future<List<PropertyOperation>> setProperties(String stanzaId, List<PropertyOperation> properties) {
        Promise<List<PropertyOperation>> promise = Promise.promise();

        root.tryWrite(properties, false);

        List<PropertyOperation> normalProperties = new ArrayList<>();

        for (PropertyOperation property : properties) {
            if (property.isNotError()) {
                normalProperties.add(property);
            }
        }

        if (normalProperties.isEmpty()) {
            promise.complete(properties);
        } else {
            SetProperties.Query query = new SetProperties.Query(stanzaId, normalProperties);
            this.send(query, ar -> {
                if (ar.succeeded()) {
                    Map<String, PropertyOperation> results = ((SetProperties.Result) ar.result()).properties().stream()
                            .collect(Collectors.toMap((x -> x.pid().toString()), Function.identity()));

                    for (PropertyOperation p : normalProperties) {
                        PropertyOperation result = results.get(p.pid().toString());
                        if (result != null) {
                            p.status(result.status());
                            p.description(result.description());
                        } else {
                            p.status(Status.INTERNAL_ERROR);
                            p.description("response not contains property" );
                        }
                    }

                    promise.complete(properties);
                } else {
                    promise.fail(ar.cause());
                }
            });
        }

        return promise.future();
    }

    @Override
    public Future<List<ActionOperation>> invokeActions(String stanzaId, List<ActionOperation> actions) {
        Promise<List<ActionOperation>> promise = Promise.promise();

        root.tryInvoke(actions);

        List<ActionOperation> normalActions = new ArrayList<>();

        for (ActionOperation action : actions) {
            if (action.isNotError()) {
                normalActions.add(action);
            }
        }

        if (normalActions.isEmpty()) {
            promise.complete(actions);
        } else {
            InvokeActions.Query query = new InvokeActions.Query(stanzaId, normalActions);
            this.send(query, ar -> {
                if (ar.succeeded()) {
                    Map<String, ActionOperation> results = ((InvokeActions.Result) ar.result()).actions().stream()
                            .collect(Collectors.toMap((x -> x.aid().toString()), Function.identity()));

                    for (ActionOperation p : normalActions) {
                        ActionOperation result = results.get(p.aid().toString());
                        if (result != null) {
                            p.status(result.status());
                            p.description(result.description());
                            p.out(result.out().values());
                        } else {
                            p.status(Status.INTERNAL_ERROR);
                            p.description("response not contains action" );
                        }
                    }

                    promise.complete(actions);
                } else {
                    promise.fail(ar.cause());
                }
            });
        }

        return promise.future();
    }

    @Override
    public Future<PropertyOperation> getProperty(String stanzaId, PropertyOperation property) {
        return getProperties(stanzaId, Collections.singletonList(property)).map(x -> x.get(0));
    }

    @Override
    public Future<PropertyOperation> setProperty(String stanzaId, PropertyOperation property) {
        return setProperties(stanzaId, Collections.singletonList(property)).map(x -> x.get(0));
    }

    @Override
    public Future<ActionOperation> invokeAction(String stanzaId, ActionOperation action) {
        return invokeActions(stanzaId, Collections.singletonList(action)).map(x -> x.get(0));
    }

    private void onRecv(WebSocketFrame frame) {
        try {
            if (frame.isBinary()) {
                if (frameCodec == null) {
                    logger.error("frameCodec is null, but frame is binary");
                } else {
                    byte[] out = frameCodec.decrypt(frame.binaryData().getBytes());
                    Buffer buffer = BufferImpl.buffer(out);
                    logger.info(this.deviceId() + " recv binary frame: " + buffer);
                    JsonObject o = new JsonObject(buffer.toString().trim());
                    handleStanza(stanzaCodec.decode(o));
                }
            } else if (frame.isText()) {
                logger.info("recv text frame: " + frame.textData());
                JsonObject o = new JsonObject(frame.textData());
                handleStanza(stanzaCodec.decode(o));
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e instanceof DecodeException) {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid json: " + e.getMessage()));
            } else if (e instanceof ClassCastException) {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid message: " + e.getMessage()));
            }
        }
    }

    private void onEnd(Void aVoid) {
        logger.info("onEnd");
    }

    private void onClose(Void aVoid) {
        logger.info("onClose");

        this.cleanup();

        if (this.root != null) {
            this.offline(UUID.randomUUID().toString(), this.root);
            this.handler.onInactive(this);
        }
    }

    private void offline(String id, DeviceImage device) {
        for (DeviceImage child : device.children().values()) {
            offline(id, child);
        }

        handler.offline(this, device, id);
    }

    private void handleStanza(Stanza stanza) {
        switch (stanza.stanzaType()) {
            case IQ:
                handleIQ((IQ) stanza);
                break;

            case MESSAGE:
                handleMessage((Message<? extends Notice>) stanza);
                break;

            default:
                break;
        }
    }

    private void handleIQ(IQ iq) {
        switch (iq.type()) {
            case QUERY:
                handleQuery((IQQuery) iq);
                break;

            case RESULT:
                handleResult((IQResult) iq);
                break;

            case ERROR:
                handleError((IQError) iq);
                break;

            default:
                logger.info("invalid IQ: " + iq.type());
                break;
        }
    }

    private void handleQuery(IQQuery query) {
        Handler<IQQuery> handler = queryHandlers.get(query.method());
        if (handler != null) {
            try {
                handler.handle(query);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            logger.info("Query Handler not found: " + query.method());
            this.send(query.error(Status.QUERY_NOT_SUPPORTED, "Query Handler not found"));
        }
    }

    private void handleResult(IQResult result) {
        ResultHandler handler = resultHandlers.remove(result.id());
        if (handler != null) {
            try {
                handler.handle(Future.succeededFuture(result));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            logger.info("Result Handler not found: " + result.id());
        }
    }

    private void handleError(IQError error) {
        ResultHandler handle = resultHandlers.remove(error.id());
        if (handle != null) {
            try {
                handle.handle(Future.failedFuture(new IotError(error.status(), error.description())));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            logger.info("Error Handler not found: " + error.id());
        }
    }

    private void handleMessage(Message<? extends Notice> message) {
        //重置设备消息的时间戳
        message.payload().timestamp(System.currentTimeMillis());
        Handler<Message<? extends Notice>> handler = messageHandlers.get(message.topic());
        if (handler != null) {
            try {
                handler.handle(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            logger.info("Message Handler not found: " + message.topic());
        }

        //
        send(message);
    }

    private void onInitialize(IQQuery query) {
        try {
            this.id = query.id() + "#s";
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

    private void onVerifyFinish(IQQuery query) {
        verifier.handle((VerifyFinish.Query) query)
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        XcpFrameCodecType type = verifier.sessionKey().getFrameCodecType();
                        if (type != XcpFrameCodecType.NOT_CRYPT) {
                            byte[] inKey = verifier.sessionKey().getDeviceToServer();
                            byte[] outKey = verifier.sessionKey().getServerToDevice();
                            frameCodec = new WebSocketBinaryFrameCodec(type, inKey, outKey);
                        }

                        this.handleVerifyFinishResult(ar.result());
                    } else {
                        ar.cause().printStackTrace();
                        Throwable t = ar.cause();
                        if (t instanceof IotError) {
                            IotError e = (IotError)t;
                            logger.info("onVerifyFinished Error: " + e.status() + " " + e.description());
                            this.write(query.error(e.status(), e.description()));
                        } else if (t instanceof HttpError) {
                            HttpError e = (HttpError)t;
                            logger.info("onVerifyFinished Exception: " + e.msg() + " " + e.description());
                            this.write(query.error(Status.INTERNAL_ERROR, e.description()));
                        } else {
                            logger.info("onVerifyFinished Exception: " + t.toString());
                            this.write(query.error(Status.UNDEFINED, t.toString()));
                        }

                        this.close();
                    }
                });
    }

    private void onGetAccessKey(IQQuery query) {
        GetAccessKey.Query q = (GetAccessKey.Query)query;

        accessKey.get(root.did()).onComplete(ar -> {
            if (ar.succeeded()) {
                this.write(q.result(ar.result()));
            } else {
                this.write(q.error(Status.INTERNAL_ERROR, ar.cause().getMessage()));
            }
        });
    }

    private void onSetAccessKey(IQQuery query) {
        SetAccessKey.Query q = (SetAccessKey.Query)query;

        if (q.key().length() < Constant.ACCESS_KEY_MIN_LENGTH) {
            this.write(q.error(Status.ACCESS_KEY_INVALID, "access-key too short"));
            return;
        }

        accessKey.set(q.id(), root.did(), q.key()).onComplete(ar -> {
            if (ar.succeeded()) {
                handler.onAccessKeyChanged(this, root.did(), q.key(), q.id());
                this.write(q.result());
            } else {
                this.write(q.error(Status.INTERNAL_ERROR, ar.cause().toString()));
            }
        });
    }

    private void onGetOwners(IQQuery query) {
        GetOwners.Query q = (GetOwners.Query)query;

        ownership.getOwners(this.deviceId())
                .onSuccess(x -> this.write(q.result(x)))
                .onFailure(e -> {
                    if (e instanceof IotError) {
                        IotError error = (IotError) e;
                        this.write(q.error(error.status(), error.description()));
                    } else {
                        this.write(q.error(Status.INTERNAL_ERROR, e.getMessage()));
                    }
                });
    }

    private void onAddOwner(IQQuery query) {
        AddOwner.Query q = (AddOwner.Query)query;

        ownership.addOwner(this.deviceId(), q.owner())
                .onSuccess(x -> {
                    this.write(q.result());
                })
                .onFailure(e -> {
                    if (e instanceof IotError) {
                        IotError error = (IotError) e;
                        this.write(q.error(error.status(), error.description()));
                    } else {
                        this.write(q.error(Status.INTERNAL_ERROR, e.getMessage()));
                    }
                });
    }

    private void onRemoveOwner(IQQuery query) {
        RemoveOwner.Query q = (RemoveOwner.Query)query;

        ownership.removeOwner(this.deviceId(), q.owner())
                .onSuccess(x -> {
                    this.write(q.result());
                })
                .onFailure(e -> {
                    if (e instanceof IotError) {
                        IotError error = (IotError) e;
                        this.write(q.error(error.status(), error.description()));
                    } else {
                        this.write(q.error(Status.INTERNAL_ERROR, e.getMessage()));
                    }
                });
    }

    private void onPropertiesChanged(IQQuery query) {
        logger.info("onPropertiesChanged: " + query.id());

        PropertiesChanged.Query q = (PropertiesChanged.Query)query;
        root.onPropertiesChanged(q.properties());
        List<PropertyOperation> list = q.properties().stream().filter(p -> p.status() == 0).collect(Collectors.toList());
        if (!list.isEmpty()) {
            handler.onPropertiesChanged(this, list, q.id());
        }

        this.write(q.result(q.properties()));
    }

    private void onEventOccurred(IQQuery query) {
        logger.info("onEventOccurred: " + query.id());

        EventOccurred.Query q = (EventOccurred.Query)query;

        root.tryEventOccurred(q.event());
        if (q.event().isNotError()) {
            handler.onEventOccurred(this, q.event(), q.id());
            this.write(q.result());
        } else {
            this.write(q.error(q.event().status(), q.event().description()));
        }
    }

    private void onByebye(IQQuery query) {
        handler.onChildrenInactive(this, this.root, query.id())
                .onSuccess(x -> {
                    Byebye.Query q = (Byebye.Query) query;
                    this.write(q.result());
                    this.close();
                })
                .onFailure(e -> {
                    e.printStackTrace();
                    logger.error(e.getMessage());
                });
    }

    private void onPing(IQQuery query) {
        Ping.Query q = (Ping.Query) query;
        send(q.result());
    }

    private void onDeviceMessage(Message<? extends Notice> message) {
        DeviceMessage m = (DeviceMessage) message;

        switch (m.payloadType()) {
            case PROPERTIES_CHANGED:
                onPropertiesChanged(message.id(), (DevicePropertiesChanged) m.payload());
                break;

            case EVENT_OCCURRED:
                onEventOccurred(message.id(), (DeviceEventOccurred) m.payload());
                break;

            case CHILDREN_REMOVED:
                onChildrenRemoved(message.id(), (DeviceChildrenRemoved) m.payload());
                break;

            case CHILDREN_ADDED:
                onChildrenAdded(message.id(), (DeviceChildrenAdded) m.payload());
                break;

            case SUMMARY_CHANGED:
                onSummaryChanged(message.id(), (DeviceSummaryChanged) m.payload());
                break;

            default:
                break;
        }
    }

//    private void onChildOnline(String id, DeviceOnline record) {
//        DeviceImage device = root.getNode(record.did());
//        if (device != null) {
//            device.summary().online(true);
//            onlineHandler.accept(this, device, id);
//        } else {
//            logger.error("child not found: " + record.did());
//        }
//    }
//
//    private void onChildOffline(String id, DeviceOffline record) {
//        DeviceImage device = root.getNode(record.did());
//        if (device != null) {
//            device.summary().online(false);
//            offlineHandler.accept(this, device, id);
//        } else {
//            logger.error("child not found: " + record.did());
//        }
//    }

    private void onPropertiesChanged(String stanzaId, DevicePropertiesChanged record) {
        root.onPropertiesChanged(record.properties());
        List<PropertyOperation> changed = record.properties().stream().filter(p -> p.status() == 0).collect(Collectors.toList());
        if (!changed.isEmpty()) {
            handler.onPropertiesChanged(this, changed, stanzaId);
        } else {
            logger.debug("valid changed properties is 0!");
        }
    }

    private void onEventOccurred(String stanzaId, DeviceEventOccurred occurred) {
        root.tryEventOccurred(occurred.event());
        if (occurred.event().isNotError()) {
            handler.onEventOccurred(this, occurred.event(), stanzaId);
        } else {
            logger.debug("valid event is 0!");
        }
    }

    private void onSummaryChanged(String stanzaId, DeviceSummaryChanged changed) {
        DeviceImage device = root.getNode(changed.did());
        if (device == null) {
            logger.error("onSummaryChanged error, did not found: " + changed.did());
            return;
        }

        device.online(changed.summary().online());

        if (!device.summary().type().equals(changed.summary().type())) {
            factory.newInstance(changed.did(), changed.summary())
                    .onSuccess(image -> {
                        root.remove(image.did());
                        root.add(image);
                    })
                    .onFailure(t -> logger.error("create DeviceImage error: " + t.getMessage()));
        }

        handler.onSummaryChanged(this, changed.did(), changed.summary(), stanzaId);
    }

    private void onChildrenAdded(String stanzaId, DeviceChildrenAdded record) {
        factory.newInstances(record.children())
                .map(x -> saveChildren(stanzaId, x))
                .compose(this::getChildrenProperties)
                .map(this::doChildrenOnline)
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        logger.info("onChildrenAdded succeeded!");
                    } else {
                        logger.error("onChildrenAdded failed: " + ar.cause().toString());
                        this.socket.close();
                        this.cleanup();
                    }
                });
    }

    private void onChildrenRemoved(String stanzaId, DeviceChildrenRemoved record) {
        List<DeviceImage> removed = new ArrayList<>();

        for (String childId : record.children()) {
            DeviceImage device = root.remove(childId);
            if (device != null) {
                removed.add(device);
            } else {
                logger.warn("remove child error, childId: " + childId);
            }
        }

        handler.onChildrenRemoved(this, removed, stanzaId);
    }

    @Override
    public void write(Stanza stanza) {
        JsonObject o = stanzaCodec.encode(stanza);
        String text = o.encode();

        try {
            if (frameCodec == null) {
                logger.info("send text frame: " + text);
                this.socket.writeFinalTextFrame(text);
            } else {
                logger.info("send binary frame: " + text);
                byte[] out = frameCodec.encrypt(text.getBytes());
                Buffer buffer = Buffer.buffer(out);
                this.socket.writeFinalBinaryFrame(buffer);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("send failed, exception: " + e);
        }
    }

    private void cleanup() {
        if (root != null) {
            root.online(false);
        }

        this.verified = false;
    }

    private void checkVerified() {
        if (! this.verified) {
            throw new IllegalStateException("Connection not verified yet");
        }
    }

    private void handleVerifyFinishResult(VerifyFinish.Result result) {
        doActive(verifier.did(), verifier.summary())
                .map(x -> doOnline())
                .map(x -> doVerifyFinished(x, result))
                .compose(this::postActive)
                .onSuccess(x -> {
                    logger.info("active succeeded!");
                })
                .onFailure(e -> {
                    logger.info("active failed: " + e.getMessage());
                    e.printStackTrace();
                    this.verified = false;
                    this.cleanup();
                });
    }

    private Future<DeviceImage> doActive(String did, Summary summary) {
        return factory.newInstance(did, summary)
                .compose(this::active);
    }

    private DeviceImage doVerifyFinished(DeviceImage device, VerifyFinish.Result result) {
        this.verified = true;
        this.write(result);
        return device;
    }

    private DeviceImage doOnline() {
        this.handler.online(this, this.root, UUID.randomUUID().toString());
        return this.root;
    }

    private Future<DeviceImage> active(DeviceImage device) {
        logger.info("active: " + device.did());
        this.addMessageHandler(DeviceMessage.TOPIC, this::onDeviceMessage);
        this.root = device;
        return this.handler.onActive(this).map(x -> device);
    }

    private Future<Void> postActive(DeviceImage device) {
        Promise<Void> promise = Promise.promise();

        logger.info("postActive: " + device.did());

        getProperties(device)
                .compose(this::getChildren)
                .compose(factory::newInstances)
                .compose(this::getChildrenProperties)
                .map(this::doChildrenOnline)
                .compose(this::activeChildren)
                .onSuccess(x -> {
                    logger.info("postActive succeeded!");
                    promise.complete();
                })
                .onFailure(e -> {
                    e.printStackTrace();
                    logger.info("postActive failed: " + e.toString());
                    promise.fail(e);
                });

        return promise.future();
    }

    private Future<List<DeviceImage>> activeChildren(List<DeviceImage> children) {
        logger.info("activeChildren: " + children.size());

        try {
            String stanzaId = UUID.randomUUID().toString();

            if (!children.isEmpty()) {
                List<DeviceImage> devices = this.root.add(children);
                return this.handler.onChildrenActive(this, devices, stanzaId).map(x -> children);
            } else {
                return this.handler.onChildrenActive(this, new ArrayList<>(), stanzaId).map(x -> children);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("activeChildren error: " + e);

            return Future.succeededFuture(children);
        }
    }

    private List<DeviceImage> doChildrenOnline(List<DeviceImage> children) {
        String stanzaId = UUID.randomUUID().toString();

        for (DeviceImage device : children) {
            if (device.summary().online()) {
                this.handler.online(this, device, stanzaId);
            } else {
                this.handler.offline(this, device, stanzaId);
            }
        }

        return children;
    }

    private List<DeviceImage> saveChildren(String stanzaId, List<DeviceImage> children) {
        logger.info("saveChildren: " + children.size());

        try {
            if (!children.isEmpty()) {
                logger.info(DeviceImageCodec.encode(this.root).encode());
                List<DeviceImage> devices = this.root.add(children);
                handler.onChildrenAdded(this, devices, stanzaId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("saveChildren error: " + e);
        }

        return children;
    }

    private Future<DeviceImage> getProperties(DeviceImage device) {
        Promise<DeviceImage> promise = Promise.promise();

        logger.info("getProperties: " + device.did());

        List<PropertyOperation> properties = device.getReadablePropertyIDs().stream().map(PropertyOperation::new).collect(Collectors.toList());
        GetProperties.Query query = new GetProperties.Query(nextStanzaId(), properties);

        this.send(query, ar -> {
            List<PropertyOperation> results = new ArrayList<>();

            if (ar.succeeded()) {
                logger.info("getProperties succeeded: " + device.did());
                results = ((GetProperties.Result) ar.result()).properties();
            } else {
                logger.info("getProperties failed: " + device.did() + ", cause: " + ar.cause());
                ar.cause().printStackTrace();

                Throwable t = ar.cause();
                if (t instanceof IotError) {
                    IotError e = (IotError) t;

                    for (PropertyOperation p : query.properties()) {
                        p.status(e.status()).description(e.description());
                        results.add(p);
                    }
                } else {
                    for (PropertyOperation p : query.properties()) {
                        p.status(Status.INTERNAL_ERROR).description(t.getMessage());
                        results.add(p);
                    }
                }
            }

            device.onGetProperties(results);
            promise.complete(device);
        });

        return promise.future();
    }

    private Future<List<DeviceImage>> getChildrenProperties(List<DeviceImage> children) {
        if (!children.isEmpty()) {
            return FutureMerger.merge(children.stream().map(this::getProperties).collect(Collectors.toList()));
        } else {
            return Future.succeededFuture(new ArrayList<>());
        }
    }

    private Future<List<Device>> getChildren(DeviceImage device) {
        Promise<List<Device>> promise = Promise.promise();

        logger.info("getChildren: " + device.did());

        this.send(new GetChildren.Query(nextStanzaId(), device.did()), ar -> {
            if (ar.succeeded()) {
                if (ar.result() instanceof GetChildren.Result) {
                    List<Device> children = ((GetChildren.Result) ar.result()).children();
                    promise.complete(children);
                } else if (ar.result() instanceof IQError) {
                    IQError error = (IQError) ar.result();
                    logger.info(String.format("getChildren error: %d %s", error.status(), error.description()));
                    promise.complete(new ArrayList<>());
                } else {
                    logger.info("getChildren error, invalid result: " + ar.result().getClass().getSimpleName());
                    promise.complete(new ArrayList<>());
                }
            } else {
                Throwable e = ar.cause();

                if (e instanceof IotError) {
                    IotError error = (IotError) e;
                    logger.info(String.format("getChildren failed: %d, %s", error.status(), error.description()));
                } else {
                    e.printStackTrace();
                }

                promise.complete(new ArrayList<>());
            }
        });

        return promise.future();
    }
}