package cn.geekcity.xiot.xcp.vertx.event.client.example;

import cn.geekcity.xiot.spec.codec.vertx.notice.DeviceNoticeCodec;
import cn.geekcity.xiot.spec.codec.vertx.notice.OwnerNoticeCodec;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.xcp.vertx.ssl.event.client.XcpEventClient;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.AsyncResult;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

public class EventExample extends AbstractVerticle {

    private final String TAG = EventExample.class.getSimpleName();
    private final Logger logger = LoggerFactory.getLogger(TAG);
    private XcpEventClient client;
    private long reconnectTimerId = -1;

    public EventExample() {
    }

    @Override
    public void start(Promise<Void> promise) {
        logger.info("start connecting to server");

        client = XcpEventClient.create(vertx);
        client.addEventHandler("device-event", new DeviceNoticeCodec(), this::handleDeviceNotice);
        client.addEventHandler("owner-event", new OwnerNoticeCodec(), this::handleOwnerNotice);
        client.exceptionHandler(this::onException);

        String host = "127.0.0.1";
        int port = 9000;
        String path = "/management/event";
        client.connect(host, port, path, ar -> onConnected(ar, promise));
    }

    @Override
    public void stop(Promise<Void> stopPromise) {
        client.disconnect();
    }

    private void onConnected(AsyncResult<Void> ar, Promise<Void> promise) {
        if (ar.succeeded()) {
            logger.info("connected server");
            promise.complete();
        } else {
            logger.error("connect server failed: " + ar.cause().getMessage());
            promise.fail(ar.cause());
        }
    }

    private void onException(Throwable throwable) {
        createReconnectTimer();
    }

    private void handleDeviceNotice(Notice notice) {
        logger.info("handleDeviceNotice: " + notice.getClass().getName());

        if (notice instanceof DeviceNotice) {
            DeviceNotice n = (DeviceNotice) notice;
        }
    }

    private void handleOwnerNotice(Notice notice) {
        logger.info("handleOwnerNotice: " + notice.getClass().getName());

        if (notice instanceof OwnerNotice) {
            OwnerNotice n = (OwnerNotice) notice;
        }
    }

    //------------------------------------------------------------
    // 重连逻辑
    //------------------------------------------------------------
    private void createReconnectTimer() {
        this.reconnectTimerId = this.vertx.setTimer(3000, this::startReconnect);
    }

    private void startReconnect(long timerId) {
        logger.info("start to reconnect");

        String host = "127.0.0.1";
        int port = 9000;
        String path = "/console/event";

        client.connect(host, port, path, ar -> {
            if (ar.succeeded()) {
                logger.info("reconnect success!");
                this.stopReconnect();
            } else {
                logger.error("reconnect failure, cause: " + ar.cause().getMessage());
                this.createReconnectTimer();
            }
        });
    }

    private void stopReconnect() {
        if (this.reconnectTimerId > 0) {
            this.vertx.cancelTimer(this.reconnectTimerId);
            this.reconnectTimerId = -1;
        }
    }
}
