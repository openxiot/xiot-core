package cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl.ws;

import cn.geekcity.xiot.spec.constant.Constant;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.vertx.common.device.server.*;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.*;
import io.vertx.core.*;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.Collection;

/**
 * @author ouyang
 */
public class XcpDeviceServerWsImpl implements XcpDeviceServer {

    private static final Logger logger = LoggerFactory.getLogger(XcpDeviceServerWsImpl.class.getSimpleName());
    private final Vertx vertx;
    private final HttpServer server;
    private final HttpServerOptions options;
    private final StanzaCodec stanzaCodec;
    private final XcpDeviceFactory factory;
    private final XcpDeviceServerCipher cipher;
    private final XcpAccessKey accessKey;
    private final XcpOwnership ownership;
    private final XcpControllerType controllerType;
    private final XcpDeviceEndpointManager deviceManager;
    private final XcpControllerEndpointManager controllerManager;

    public XcpDeviceServerWsImpl(
            Vertx vertx,
            HttpServerOptions options,
            XcpDeviceServerCipher cipher,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            XcpDeviceFactory factory,
            XcpControllerType controllerType
    ) {
        if (vertx == null) {
            throw new IllegalArgumentException("vertx is null");
        }

        if (options == null) {
            throw new IllegalArgumentException("options is null");
        }

        if (cipher == null) {
            throw new IllegalArgumentException("cipher is null");
        }

        if (accessKey == null) {
            throw new IllegalArgumentException("accessKey is null");
        }

        if (ownership == null) {
            throw new IllegalArgumentException("ownership is null");
        }

        if (factory == null) {
            throw new IllegalArgumentException("factory is null");
        }

        this.vertx = vertx;
        this.server = vertx.createHttpServer(options);
        this.options = options;
        this.cipher = cipher;
        this.accessKey = accessKey;
        this.ownership = ownership;
        this.factory = factory;
        this.controllerType = controllerType;
        this.stanzaCodec = StanzaCodec.getInstance();
        this.deviceManager = XcpDeviceEndpointManager.create();
        this.controllerManager = XcpControllerEndpointManager.create(controllerType, StanzaCodec.getInstance(), this::execute);
    }

    @Override
    public XcpDeviceServer listen() {
        return listen(ar -> {});
    }

    @Override
    public XcpDeviceServer listen(int port) {
        return listen(port, ar -> {});
    }

    @Override
    public XcpDeviceServer listen(int port, String host) {
        return listen(port, host, ar -> {});
    }

    @Override
    public XcpDeviceServer listen(Handler<AsyncResult<XcpDeviceServer>> listenHandler) {
        return listen(this.options.getPort(), listenHandler);
    }

    @Override
    public XcpDeviceServer listen(int port, Handler<AsyncResult<XcpDeviceServer>> listenHandler) {
        return listen(port, this.options.getHost(), listenHandler);
    }

    @Override
    public XcpDeviceServer listen(int port, String host, Handler<AsyncResult<XcpDeviceServer>> listenHandler) {
        doListen(port, host, listenHandler);
        return this;
    }

    @Override
    public XcpDeviceServer deviceEndpointHandler(XcpDeviceEndpointHandler handler) {
        deviceManager.handler(handler);
        return this;
    }

    @Override
    public XcpDeviceServer controllerEndpointHandler(XcpControllerEndpointHandler handler) {
        controllerManager.handler(handler);
        return this;
    }

    @Override
    public int actualPort() {
        return server.actualPort();
    }

    @Override
    public Future<Void> close() {
        logger.info("close");
        deviceManager.close();
        return server.close();
    }

    @Override
    public void close(Handler<AsyncResult<Void>> completionHandler) {
        server.close(completionHandler);
    }

    @Override
    public Future<IQ> execute(IQQuery query) {
        Promise<IQ> promise = Promise.promise();

        switch (query.method()) {
            case GetProperties.METHOD:
                deviceManager.getProperties((GetProperties.Query) query).onComplete(promise);
                break;

            case SetProperties.METHOD:
                deviceManager.setProperties((SetProperties.Query) query).onComplete(promise);
                break;

            case InvokeActions.METHOD:
                deviceManager.invokeActions((InvokeActions.Query) query).onComplete(promise);
                break;

            default:
                promise.complete(query.error(Status.QUERY_NOT_SUPPORTED, "method not support: " + query.method()));
                break;
        }

        return promise.future();
    }

    @Override
    public void send(String did, Message<? extends Notice> message) {
        deviceManager.send(did, message);
    }

    @Override
    public Collection<XcpDeviceEndpoint> deviceEndpoints() {
        return deviceManager.getEndpoints();
    }

    @Override
    public Collection<XcpControllerEndpoint> controllerEndpoints() {
        return controllerManager.getEndpoints();
    }

    private void doListen(int port, String host, Handler<AsyncResult<XcpDeviceServer>> listenHandler) {
        server.webSocketHandler(this::handleWebsocket);
        server.requestHandler(controllerManager::handleRequest);
        server.listen(port, host, ar -> listenHandler.handle(ar.map(this)));
    }

    private void handleWebsocket(ServerWebSocket ws) {
        logger.info("handleWebsocket, path: " + ws.path());

        switch (ws.path()) {
            case Constant.ENDPOINT_URI:
                createDeviceEndpoint(ws);
                break;

            case Constant.CONTROLLER_URI:
                createControllerEndpoint(ws);
                break;

            default:
                ws.reject();
        }
    }

    private void createDeviceEndpoint(ServerWebSocket ws) {
        new XcpDeviceEndpointWsImpl(vertx, ws, cipher, factory, accessKey, ownership, stanzaCodec, deviceManager);
    }

    private void createControllerEndpoint(ServerWebSocket ws) {
        if (controllerType == XcpControllerType.WEBSOCKET) {
            new XcpControllerEndpointWsImpl(vertx, ws, stanzaCodec, controllerManager);
        } else {
            ws.reject();
        }
    }
}