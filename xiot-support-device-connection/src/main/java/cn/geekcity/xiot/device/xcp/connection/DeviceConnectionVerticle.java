package cn.geekcity.xiot.device.xcp.connection;

import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.intent.OperationIntentHelper;
import cn.geekcity.xiot.spec.intent.OperationIntentType;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.EventID;
import cn.geekcity.xiot.spec.xid.PropertyID;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.DeviceControlled;
import cn.geekcity.xiot.utils.future.FutureMerger;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.InvokeActions;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.SetProperties;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.EventOccurred;
import cn.geekcity.xiot.xcp.stanza.iq.device.notify.PropertiesChanged;
import cn.geekcity.xiot.xcp.vertx.ssl.device.client.XcpsDeviceClient;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class DeviceConnectionVerticle extends AbstractVerticle {

    private static final int DEFAULT_RECONNECT_SECONDS = 10;
    private static final String TAG = DeviceConnectionVerticle.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);
    private final DeviceControlled device;
    private final HttpClientOptions options;
    private String host;
    private int port;
    private XcpsDeviceClient client;
    private boolean started;
    private boolean tryReconnecting;
    private long reconnectTimer = 0;

    public DeviceConnectionVerticle(DeviceControlled device, HttpClientOptions options) {
        this.device = device;
        this.device.addPropertyObserver(this::onPropertyChanged);
        this.device.addEventObserver(this::onEventOccurred);
        this.options = options;
    }

    @Override
    public void start(Promise<Void> promise) {
        logger.info("start: " + config());

        if (! started) {
            started = true;
            tryReconnecting = false;
            reconnectTimer = 0;

            startConnect()
                    .onSuccess(x -> {
                        logger.info("Connected to server!");
                        stopReconnectTimer();
                        promise.complete();
                    })
                    .onFailure(t -> {
                        if (t instanceof IotError) {
                            IotError e = (IotError) t;
                            logger.error("Failed to connect to server: " + e.getMessage() + ", and will be retry after " + DEFAULT_RECONNECT_SECONDS + "s");
                        } else {
                            logger.error("Failed to connect to server: " + t.getMessage() + ", and will be retry after " + DEFAULT_RECONNECT_SECONDS + "s");
                        }

                        disconnectIfNecessary();
                        startReconnectTimer(DEFAULT_RECONNECT_SECONDS);
                        promise.complete();
                    });
        }
    }

    @Override
    public void stop(Promise<Void> promise) {
        logger.info("stop");

        if (started) {
            started = false;
            tryReconnecting = false;

            if (client.connected()) {
                client.disconnect();
            }

            stopReconnectTimer();
        }

        promise.complete();
    }

    private Future<Void> startConnect() {
        host = config().getString("host", "192.168.0.1");
        port = config().getInteger("port", 8081);

        client = XcpsDeviceClient.createWs(vertx, options, device.did(), device.type().toString());
        client.closeHandler(x -> onClosed());
        client.exceptionHandler(x -> onException());
        client.addQueryHandler(GetProperties.METHOD, query -> onGetProperties((GetProperties.Query) query));
        client.addQueryHandler(SetProperties.METHOD, query -> onSetProperties((SetProperties.Query) query));
        client.addQueryHandler(InvokeActions.METHOD, query -> onInvokeActions((InvokeActions.Query) query));

        return doConnect();
    }

    private Future<Void> doConnect() {
        Promise<Void> promise = Promise.promise();

        disconnectIfNecessary();

        if (started) {
            logger.info("connect " + host + ":" + port);

            client.connect(host, port, ar -> {
                if (ar.succeeded()) {
                    promise.complete();
                } else {
                    promise.fail(ar.cause());
                }
            });
        } else {
            promise.fail(new IotError(Status.INTERNAL_ERROR, "not started"));
        }

        return promise.future();
    }

    private void onException() {
        logger.info("onException");

        if (started) {
            startReconnectTimer(DEFAULT_RECONNECT_SECONDS);
        }
    }

    private void onClosed() {
        logger.info("onClosed");

        if (started) {
            startReconnectTimer(DEFAULT_RECONNECT_SECONDS);
        }
    }

    private void onGetProperties(GetProperties.Query query) {
        Collection<OperationIntent<PropertyOperation>> intents = OperationIntentHelper.from(query.properties(), OperationIntentType.GET_PROPERTIES);
        List<Future<OperationIntent<PropertyOperation>>> futures = intents.stream().map(device::execute).collect(Collectors.toList());
        FutureMerger.merge(futures).map(OperationIntentHelper::to)
                .onSuccess(x -> client.send(query.result(x)))
                .onFailure(e -> client.send(query.error(Status.INTERNAL_ERROR, e.getMessage())));
    }

    private void onSetProperties(SetProperties.Query query) {
        Collection<OperationIntent<PropertyOperation>> intents = OperationIntentHelper.from(query.properties(), OperationIntentType.SET_PROPERTIES);
        List<Future<OperationIntent<PropertyOperation>>> futures = intents.stream().map(device::execute).collect(Collectors.toList());
        FutureMerger.merge(futures).map(OperationIntentHelper::to)
                .onSuccess(x -> client.send(query.result(x)))
                .onFailure(e -> client.send(query.error(Status.INTERNAL_ERROR, e.getMessage())));
    }

    private void onInvokeActions(InvokeActions.Query query) {
        Collection<OperationIntent<ActionOperation>> intents = OperationIntentHelper.from(query.actions(), OperationIntentType.INVOKE_ACTIONS);
        List<Future<OperationIntent<ActionOperation>>> futures = intents.stream().map(device::execute).collect(Collectors.toList());
        FutureMerger.merge(futures).map(OperationIntentHelper::to)
                .onSuccess(x -> client.send(query.result(x)))
                .onFailure(e -> client.send(query.error(Status.INTERNAL_ERROR, e.getMessage())));
    }

    private void onPropertyChanged(PropertyID pid, Object value) {
        if (client.connected()) {
//            String id = UUID.randomUUID().toString();
//            DeviceNotice happened = new DevicePropertyChanged(new PropertyOperation(pid, value));
//            DeviceMessage message = new DeviceMessage(id, DeviceNoticeType.PROPERTY_CHANGED, happened);
//            client.send(message);

            PropertyOperation property = new PropertyOperation(pid, value);
            String id = client.nextStanzaId();
            PropertiesChanged.Query query = new PropertiesChanged.Query(id, Collections.singletonList(property));
            client.send(query, ar -> {
                if (ar.succeeded()) {
                    logger.error("onPropertyChanged success!");
                } else {
                    logger.error("onPropertyChanged failed: " + ar.cause().getMessage());
                }
            });
        }
    }

    private void onEventOccurred(EventID eid, Collection<ArgumentOperation> arguments) {
        if (client.connected()) {
//            String id = UUID.randomUUID().toString();
//            DeviceNotice happened = new DeviceEventOccurred(new EventOperation(eid, arguments));
//            DeviceMessage message = new DeviceMessage(id, DeviceNoticeType.EVENT_OCCURRED, happened);
//            client.send(message);

            EventOperation event = new EventOperation(eid, arguments);
            String id = client.nextStanzaId();
            EventOccurred.Query query = new EventOccurred.Query(id, event);
            client.send(query, ar -> {
                if (ar.succeeded()) {
                    logger.error("onEventOccurred success!");
                } else {
                    logger.error("onEventOccurred failed: " + ar.cause().getMessage());
                }
            });
        }
    }

    private void disconnectIfNecessary() {
        if (connected()) {
            client.disconnect();
        }
    }

    public boolean connected() {
        if (client == null) {
            return false;
        }

        return client.connected();
    }

    private void startReconnectTimer(int seconds) {
        if (!started) {
            return;
        }

        logger.error("startReconnectTimer: " + seconds);

        vertx.cancelTimer(reconnectTimer);

        reconnectTimer = vertx.setTimer(1000L * seconds, this::tryReconnect);
    }

    private void stopReconnectTimer() {
        logger.error("stopReconnectTimer");

        vertx.cancelTimer(reconnectTimer);
    }

    private void tryReconnect(long id) {
        logger.error("tryReconnect...");

        if (!tryReconnecting) {
            tryReconnecting = true;
            doConnect()
                    .onComplete(ar -> {
                        tryReconnecting = false;

                        if (ar.succeeded()) {
                            logger.error("tryReconnect finished!");
                        } else {
                            logger.error("tryReconnect failed: " + ar.cause().toString());
                        }
                    });
        } else {
            logger.error("tryReconnect already started!");
        }
    }
}
