package cn.geekcity.xiot.xcp.vertx.ssl.device.server.impl.ws;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.*;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.common.device.DeviceAccessProtocol;
import cn.geekcity.xiot.xcp.vertx.common.device.server.*;
import cn.geekcity.xiot.xcp.vertx.ssl.device.server.XcpsDeviceServer;
import io.vertx.core.*;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import javax.net.ssl.SSLPeerUnverifiedException;
import java.security.cert.Certificate;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public class XcpsDeviceServerWsImpl implements XcpsDeviceServer {

    private static final Logger logger = LoggerFactory.getLogger(XcpsDeviceServerWsImpl.class.getSimpleName());
    private final Vertx vertx;
    private final HttpServer server;
    private final HttpServerOptions options;
    private final StanzaCodec stanzaCodec;
    private final XcpDeviceFactory factory;
    private final XcpAccessKey accessKey;
    private final XcpOwnership ownership;
    private final XcpDeviceEndpointManager deviceManager;

    public XcpsDeviceServerWsImpl(
            Vertx vertx,
            HttpServerOptions options,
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

        this.vertx = vertx;
        this.server = vertx.createHttpServer(options);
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

            case GetProperty.METHOD:
                deviceManager.getProperty((GetProperty.Query) query).onComplete(promise);
                break;

            case SetProperty.METHOD:
                deviceManager.setProperty((SetProperty.Query) query).onComplete(promise);
                break;

            case InvokeAction.METHOD:
                deviceManager.invokeAction((InvokeAction.Query) query).onComplete(promise);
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
        server.webSocketHandler(this::handleWebsocket);
        server.listen(port, host, ar -> listenHandler.handle(ar.map(this)));
    }

    private void handleWebsocket(ServerWebSocket ws) {
        logger.info("handleWebsocket, path: " + ws.path());

        // PATH = /{did}/{type}
        String[] fragments = ws.path().split("/");
        if (fragments.length != 3) {
            ws.reject();
            return;
        }

        String did = fragments[1];
        String type = fragments[2];

        if (ws.isSsl()) {
            try {
                // 只有强制要求客户端提供证书时，服务端才能验证客户端的证书，否则，服务端无法获取客户端的证书信息
                logger.info("session: " + ws.sslSession().getPeerPrincipal().getName());

                Certificate[] localCertificates = ws.sslSession().getLocalCertificates();
                if (localCertificates != null) {
                    logger.info("local certificates: " + localCertificates.length);
                    for (Certificate certificate : localCertificates) {
                        logger.info("  certificate: " + certificate.toString());
                    }
                }

                Certificate[] peerCertificates = ws.sslSession().getPeerCertificates();
                if (localCertificates != null) {
                    logger.info("peer certificates: " + peerCertificates.length);
                    for (Certificate certificate : peerCertificates) {
                        logger.info("  certificate: " + certificate.toString());
                    }
                }

                // JDK17: This method is deprecated and marked for removal. Use the getPeerCertificates() method instead.
//                X509Certificate[] peerCertificateChain = ws.sslSession().getPeerCertificateChain();
//                if (localCertificates != null) {
//                    logger.info("peerCertificateChain: " + peerCertificateChain.length);
//                    for (X509Certificate certificate : peerCertificateChain) {
//                        logger.info("  certificate: " + certificate.toString());
//                    }
//                }
            } catch (SSLPeerUnverifiedException e) {
                logger.error("ssl peer unverified: " + e.getMessage());
            }
        } else {
            logger.info("session not ssl");
        }

        String protocol = ws.isSsl() ? DeviceAccessProtocol.XCP_OVER_WEBSOCKETS : DeviceAccessProtocol.XCP_OVER_WEBSOCKET;
        factory.newInstance(did, new Summary(type, true, protocol, null, did))
                .onSuccess(device -> createDeviceEndpoint(ws, device))
                .onFailure(e -> logger.error("create device endpoint failed: " + e.getMessage()));
    }

    private void createDeviceEndpoint(ServerWebSocket ws, DeviceImage device) {
        logger.info("create device endpoint, did: " + device.did() + ", type: " + device.summary().type());
        new XcpsDeviceEndpointWsImpl(vertx, ws, device, factory, accessKey, ownership, stanzaCodec, deviceManager);
    }
}