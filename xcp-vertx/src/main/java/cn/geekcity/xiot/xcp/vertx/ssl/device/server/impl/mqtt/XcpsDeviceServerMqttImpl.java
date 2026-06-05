package cn.geekcity.xiot.xcp.vertx.ssl.device.server.impl.mqtt;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.common.device.DeviceAccessProtocol;
import cn.geekcity.xiot.xcp.vertx.common.device.server.*;
import cn.geekcity.xiot.xcp.vertx.ssl.device.server.XcpsDeviceServer;
import io.netty.handler.codec.mqtt.MqttConnectReturnCode;
import io.vertx.core.*;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.mqtt.MqttEndpoint;
import io.vertx.mqtt.MqttServer;
import io.vertx.mqtt.MqttServerOptions;
import io.vertx.mqtt.impl.MyMqttServerImpl;

import javax.net.ssl.SSLPeerUnverifiedException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * @author ouyang
 */
public class XcpsDeviceServerMqttImpl implements XcpsDeviceServer {

    private static final Logger logger = LoggerFactory.getLogger(XcpsDeviceServerMqttImpl.class.getSimpleName());
    private final Vertx vertx;
    private final MqttServer server;
    private final MqttServerOptions options;
    private final StanzaCodec stanzaCodec;
    private final XcpDeviceFactory factory;
    private final XcpAccessKey accessKey;
    private final XcpOwnership ownership;
    private final XcpDeviceEndpointManager deviceManager;

    public XcpsDeviceServerMqttImpl(
            Vertx vertx,
            MqttServerOptions options,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            XcpDeviceFactory factory
    ) {
        if (vertx == null) {
            throw new IllegalArgumentException("vertx is null");
        }

        if (options == null) {
            throw new IllegalArgumentException("options is null");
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

        logger.info("option.ssl = " + options.isSsl());
        logger.info("option.useWebSocket = " + options.isUseWebSocket());

        this.vertx = vertx;
        this.server = new MyMqttServerImpl(vertx, options);
        this.options = options;
        this.accessKey = accessKey;
        this.ownership = ownership;
        this.factory = factory;
        this.stanzaCodec = StanzaCodec.getInstance();
        this.deviceManager = XcpDeviceEndpointManager.create();
    }

    @Override
    public XcpsDeviceServer listen() {
        return listen(ar -> {});
    }

    @Override
    public XcpsDeviceServer listen(int port) {
        return listen(port, ar -> {});
    }

    @Override
    public XcpsDeviceServer listen(int port, String host) {
        return listen(port, host, ar -> {});
    }

    @Override
    public XcpsDeviceServer listen(Handler<AsyncResult<XcpsDeviceServer>> listenHandler) {
        return listen(this.options.getPort(), listenHandler);
    }

    @Override
    public XcpsDeviceServer listen(int port, Handler<AsyncResult<XcpsDeviceServer>> listenHandler) {
        return listen(port, this.options.getHost(), listenHandler);
    }

    @Override
    public XcpsDeviceServer listen(int port, String host, Handler<AsyncResult<XcpsDeviceServer>> listenHandler) {
        doListen(port, host, listenHandler);
        return this;
    }

    @Override
    public XcpsDeviceServer deviceEndpointHandler(XcpDeviceEndpointHandler handler) {
        deviceManager.handler(handler);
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
    public List<Shadow> getShadow(String did) {
        return deviceManager.getShadow(did);
    }

    private void doListen(int port, String host, Handler<AsyncResult<XcpsDeviceServer>> listenHandler) {
        if (options.isUseWebSocket()) {
            logger.info("mqtt over websocket");
            server.endpointHandler(this::handleWsEndpoint);
        } else {
            logger.info("mqtt over tcp");
            server.endpointHandler(this::handleEndpoint);
        }

        server.listen(port, host, ar -> listenHandler.handle(ar.map(this)));
    }

    private void handleWsEndpoint(MqttEndpoint endpoint) {
        logger.info("handleWsEndpoint, path: " + endpoint.httpRequestURI());

        // PATH = /{did}/{type}
        if (endpoint.httpRequestURI() == null) {
            endpoint.reject(MqttConnectReturnCode.CONNECTION_REFUSED_UNSPECIFIED_ERROR);
            return;
        }

        String[] fragments = endpoint.httpRequestURI().split("/");
        if (fragments.length != 3) {
            endpoint.reject(MqttConnectReturnCode.CONNECTION_REFUSED_NOT_AUTHORIZED);
            return;
        }

        String did = fragments[1];
        String type = fragments[2];

        if (endpoint.isSsl()) {
            try {
                // 只有强制要求客户端提供证书时，服务端才能验证客户端的证书，否则，服务端无法获取客户端的证书信息
                logger.info("session: " + endpoint.sslSession().getPeerPrincipal().getName());
            } catch (SSLPeerUnverifiedException e) {
                logger.error("ssl peer unverified: " + e.getMessage());
            }
        } else {
            logger.info("session not ssl");
        }

        factory.newInstance(did, new Summary(type, true))
                .onSuccess(device -> createDeviceEndpoint(endpoint, device))
                .onFailure(e -> logger.error("create device endpoint failed: " + e.getMessage()));
    }

    private void handleEndpoint(MqttEndpoint endpoint) {
        logger.info("handleEndpoint: " + endpoint.clientIdentifier());

        String did = "aaa";
        String type = "urn:ke-spec:device:gateway:00000001:ke:homepad:1";

        if (endpoint.isSsl()) {
            try {
                // 只有强制要求客户端提供证书时，服务端才能验证客户端的证书，否则，服务端无法获取客户端的证书信息
                logger.info("session: " + endpoint.sslSession().getPeerPrincipal().getName());
            } catch (SSLPeerUnverifiedException e) {
                logger.error("ssl peer unverified: " + e.getMessage());
            }
        } else {
            logger.info("session not ssl");
        }

        factory.newInstance(did, new Summary(type, true, DeviceAccessProtocol.XCP_OVER_MQTTS, null, did))
                .onSuccess(device -> createDeviceEndpoint(endpoint, device))
                .onFailure(e -> logger.error("create device endpoint failed: " + e.getMessage()));
    }

    private void createDeviceEndpoint(MqttEndpoint endpoint, DeviceImage device) {
        logger.info("create device endpoint, did: " + device.did() + ", type: " + device.summary().type());
        new XcpsDeviceEndpointMqttImpl(vertx, endpoint, device, factory, accessKey, ownership, stanzaCodec, deviceManager);
    }
}