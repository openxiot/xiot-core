package cn.geekcity.xiot.xcp.vertx.controller.client.example;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.message.device.DeviceMessageCodec;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.GetProperties;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.stanza.message.device.DeviceMessage;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.XcpControllerClient;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 实现的效果:
 * 1. 连接 server 并发送 get properties query;
 * 2. 处理 server 发送的 notice message;
 * 3. 掉线重连;
 *
 * @author malongbo
 */
public abstract class AbstractExample extends AbstractVerticle {
    private final String TAG = "AbstractExample";

    protected final Logger logger;
    protected XcpControllerClient client;

    protected final StanzaCodec stanzaCodec;
    protected long reconnectTimerId = 0;

    public AbstractExample() {
        this.logger = LoggerFactory.getLogger("example");
        this.stanzaCodec = StanzaCodec.getInstance();
    }

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        client.addMessageHandler(DeviceMessage.TOPIC, this::handleDeviceMessage);
        client.closeHandler(this::onClose);

        logger.info("start connecting to server");
        client.connect("token", ar -> {
            if (ar.succeeded()) {
                this.stopReconnect();
                logger.info("connected server");
                startPromise.complete();
                vertx.setTimer(5000, timer -> getProperties());
            } else {
                logger.error("connect server failed: " + ar.cause().getMessage());
                startPromise.fail(ar.cause().getMessage());
            }
        });
    }

    @Override
    public void stop(Promise<Void> stopPromise) throws Exception {
        this.stopReconnect();
        this.client.disconnect(ar -> {
            if (ar.succeeded()) {
                stopPromise.complete();
            } else {
                stopPromise.fail(ar.cause());
            }
        });
    }

    protected void handleDeviceMessage(Message<? extends Notice> notice) {
        DeviceMessageCodec codec = new DeviceMessageCodec();
        DeviceMessage event = (DeviceMessage) notice;
        logger.info(String.format("received device message, type: %s, data: %s",
                event.type(), codec.encode(event)));
    }

    protected void getProperties() {
        List<PropertyOperation> properties = new ArrayList<>();
        properties.add(new PropertyOperation("aaa.1.1"));
        GetProperties.Query query = new GetProperties.Query("001", properties);
        this.client.send(query, r -> {
            if (r.succeeded()) {
                logger.info("get properties succeed. result: " + stanzaCodec.encode(r.result()).toString());
            } else {
                logger.info("get properties failure, cause: " + r.cause().getMessage());
            }
        });
    }

    protected void onClose(Void event) {
        this.createReconnectTimer();
    }

    private void createReconnectTimer() {
        this.reconnectTimerId = this.vertx.setTimer(3000, this::startReconnect);
    }

    private void startReconnect(long timerId) {
        logger.info("start to reconnect");
        client.connect("token", ar -> {
            if (ar.succeeded()) {
                logger.info("reconnect success!");
            } else {
                logger.error("reconnect failure, cause: " + ar.cause().getMessage());
                this.createReconnectTimer();
            }
        });
    }

    protected void stopReconnect() {
        if (this.reconnectTimerId > 0) {
            this.vertx.cancelTimer(this.reconnectTimerId);
        }
    }
}
