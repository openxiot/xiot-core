package cn.geekcity.xiot.device.xcp.controller;

import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceEventOccurred;
import cn.geekcity.xiot.spec.notice.device.impl.DevicePropertyChanged;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.xid.EventID;
import cn.geekcity.xiot.spec.xid.PropertyID;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.DeviceControlled;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.*;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetShadow;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetShadows;
import cn.geekcity.xiot.xcp.stanza.message.device.DeviceMessage;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerEndpoint;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerServer;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.ws.XcpControllerServerWsOptions;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class DeviceControllerVerticle extends AbstractVerticle {

    private static final int DEFAULT_PORT = 9090;
    private static final int DEFAULT_TIMEOUT = 180;
    private static final String DEBUGGER_WEBROOT = "debugger/webroot/browser";
    private static final String TAG = DeviceControllerVerticle.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);
    private final DeviceControllerHandler handler;
    private XcpControllerServer server;

    public DeviceControllerVerticle(DeviceControlled device) {
        this.handler = new DeviceControllerHandler(device);
        device.addPropertyObserver(this::onPropertyChanged);
        device.addEventObserver(this::onEventOccurred);
    }

    public int port() {
        return server.actualPort();
    }

    @Override
    public void start(Promise<Void> promise) {
        logger.info("start: " + config());

        XcpControllerServerWsOptions options = new XcpControllerServerWsOptions();
        options.setPort(config().getInteger("port", DEFAULT_PORT));
        options.setIdleTimeoutUnit(TimeUnit.SECONDS);
        options.setKeepAliveTimeout(config().getInteger("timeout", DEFAULT_TIMEOUT));

        server = XcpControllerServer.createWs(vertx, DEBUGGER_WEBROOT, options, new StanzaCodec(), handler);
        server.addQueryHandler(GetProperty.METHOD, (endpoint, query) -> onGetProperty(endpoint, (GetProperty.Query) query));
        server.addQueryHandler(GetProperties.METHOD, (endpoint, query) -> onGetProperties(endpoint, (GetProperties.Query) query));
        server.addQueryHandler(SetProperty.METHOD, (endpoint, query) -> onSetProperty(endpoint, (SetProperty.Query) query));
        server.addQueryHandler(SetProperties.METHOD, (endpoint, query) -> onSetProperties(endpoint, (SetProperties.Query) query));
        server.addQueryHandler(InvokeAction.METHOD, (endpoint, query) -> onInvokeAction(endpoint, (InvokeAction.Query) query));
        server.addQueryHandler(InvokeActions.METHOD, (endpoint, query) -> onInvokeActions(endpoint, (InvokeActions.Query) query));
        server.addQueryHandler(GetShadow.METHOD, (endpoint, query) -> onGetShadow(endpoint, (GetShadow.Query) query));
        server.addQueryHandler(GetShadows.METHOD, (endpoint, query) -> onGetShadows(endpoint, (GetShadows.Query) query));
        server.listen(ar -> {
            if (ar.succeeded()) {
                logger.info("DeviceControllerServer is listening on port: " + ar.result().actualPort());
                promise.complete();
            } else {
                logger.error("DeviceControllerServer start failed: " + ar.cause().getMessage());
                promise.fail(ar.cause());
            }
        });
    }

    @Override
    public void stop(Promise<Void> promise) {
        logger.info("stop");

        server.close()
                .onSuccess(x -> {
                    logger.info("stop success!");
                    promise.complete();
                })
                .onFailure(e -> {
                    logger.error("stop failure, cause: " + e.getMessage());
                    promise.fail(e);
                });
    }

    private Future<IQ> onGetProperty(XcpControllerEndpoint endpoint, GetProperty.Query query) {
        return handler.getProperty(query.property()).map(query::result);
    }

    private Future<IQ> onGetProperties(XcpControllerEndpoint endpoint, GetProperties.Query query) {
        return handler.getProperties(query.properties()).map(query::result);
    }

    private Future<IQ> onSetProperty(XcpControllerEndpoint endpoint, SetProperty.Query query) {
        return handler.setProperty(query.property()).map(query::result);
    }

    private Future<IQ> onSetProperties(XcpControllerEndpoint endpoint, SetProperties.Query query) {
        return handler.setProperties(query.properties()).map(query::result);
    }

    private Future<IQ> onInvokeAction(XcpControllerEndpoint endpoint, InvokeAction.Query query) {
        return handler.invokeAction(query.action()).map(query::result);
    }

    private Future<IQ> onInvokeActions(XcpControllerEndpoint endpoint, InvokeActions.Query query) {
        return handler.invokeActions(query.actions()).map(query::result);
    }

    private Future<IQ> onGetShadow(XcpControllerEndpoint endpoint, GetShadow.Query query) {
        return handler.getShadow(query.did()).map(query::result);
    }

    private Future<IQ> onGetShadows(XcpControllerEndpoint endpoint, GetShadows.Query query) {
        return handler.getShadows(query.devices()).map(query::result);
    }

    private void onPropertyChanged(PropertyID pid, Object value) {
        String id = UUID.randomUUID().toString();
        DeviceNotice happened = new DevicePropertyChanged(new PropertyOperation(pid, value));
        DeviceMessage message = new DeviceMessage(id, DeviceNoticeType.PROPERTY_CHANGED, happened);
        server.send(message);
    }

    private void onEventOccurred(EventID eid, Collection<ArgumentOperation> arguments) {
        String id = UUID.randomUUID().toString();
        DeviceNotice happened = new DeviceEventOccurred(new EventOperation(eid, arguments));
        DeviceMessage message = new DeviceMessage(id, DeviceNoticeType.EVENT_OCCURRED, happened);
        server.send(message);
    }
}
