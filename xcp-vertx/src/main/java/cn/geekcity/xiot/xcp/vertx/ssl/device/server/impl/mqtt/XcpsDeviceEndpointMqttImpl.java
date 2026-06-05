package cn.geekcity.xiot.xcp.vertx.ssl.device.server.impl.mqtt;

import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.vertx.common.device.DeviceAccessProtocol;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpAccessKey;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceEndpointHandler;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceFactory;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpOwnership;
import cn.geekcity.xiot.xcp.vertx.ssl.device.server.impl.XcpsDeviceEndpoint;
import io.netty.handler.codec.mqtt.MqttQoS;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.JsonObject;
import io.vertx.core.net.SocketAddress;
import io.vertx.mqtt.MqttEndpoint;
import io.vertx.mqtt.MqttTopicSubscription;
import io.vertx.mqtt.messages.MqttPublishMessage;
import io.vertx.mqtt.messages.MqttSubscribeMessage;
import io.vertx.mqtt.messages.MqttUnsubscribeMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public class XcpsDeviceEndpointMqttImpl extends XcpsDeviceEndpoint {

    private static final String MQTT_TOPIC_STANZA = "stanza";
    private final MqttEndpoint endpoint;

    public XcpsDeviceEndpointMqttImpl(
            Vertx vertx,
            MqttEndpoint endpoint,
            DeviceImage root,
            XcpDeviceFactory factory,
            XcpAccessKey accessKey,
            XcpOwnership ownership,
            StanzaCodec stanzaCodec,
            XcpDeviceEndpointHandler handler
    ) {
        super(vertx, root, factory, accessKey, ownership, stanzaCodec, handler);

        this.endpoint = endpoint;
        this.endpoint.closeHandler(this::onClose);
        this.endpoint.exceptionHandler(this::onException);
        this.endpoint.accept(true);
        this.endpoint.subscribeHandler(this::onSubscribe);
        this.endpoint.unsubscribeHandler(this::onUnsubscribe);
        this.endpoint.publishHandler(this::onPublish);
        this.endpoint.publishReleaseHandler(endpoint::publishComplete);

        doActive()
                .map(x -> doOnline())
                .compose(this::postActive)
                .onSuccess(x -> {
                    logger.info("active succeeded!");
                })
                .onFailure(e -> {
                    logger.info("active failed: " + e.getMessage());
                    endpoint.close();
                    this.cleanup();
                });
    }

    @Override
    public void close() {
        this.endpoint.close();
        this.cleanup();
    }

    @Override
    public SocketAddress localAddress() {
        return endpoint.localAddress();
    }

    @Override
    public SocketAddress remoteAddress() {
        return endpoint.remoteAddress();
    }

    @Override
    public boolean connected() {
        return this.endpoint.isConnected();
    }

    @Override
    public String protocol() {
        return DeviceAccessProtocol.XCP_OVER_MQTTS;
    }

    private void onSubscribe(MqttSubscribeMessage subscribe) {
        logger.info("onSubscribe: " + subscribe.topicSubscriptions());
        List<MqttQoS> grantedQosLevels = new ArrayList<>();

        for (MqttTopicSubscription s : subscribe.topicSubscriptions()) {
            logger.info("Subscription for " + s.topicName() + " with QoS " + s.qualityOfService());
            grantedQosLevels.add(s.qualityOfService());
        }

        endpoint.subscribeAcknowledge(subscribe.messageId(), grantedQosLevels);

//        // just as example, publish a message on the first topic with requested QoS
//        endpoint.publish(subscribe.topicSubscriptions().get(0).topicName(),
//                Buffer.buffer("Hello from the Vert.x MQTT server"),
//                subscribe.topicSubscriptions().get(0).qualityOfService(),
//                false,
//                false);

        // specifing handlers for handling QoS 1 and 2
        endpoint.publishAcknowledgeHandler(messageId -> {

            logger.info("Received ack for message = " + messageId);

        }).publishReceivedHandler(endpoint::publishRelease).publishCompletionHandler(messageId -> {

            logger.info("Received ack for message = " + messageId);
        });
    }

    private void onUnsubscribe(MqttUnsubscribeMessage unsubscribe) {
        for (String t : unsubscribe.topics()) {
            logger.info("Unsubscription for " + t);
        }

        // ack the subscriptions request
        endpoint.unsubscribeAcknowledge(unsubscribe.messageId());
    }

    private void onPublish(MqttPublishMessage message) {
        logger.info("onPublish: " + message.topicName() + " -> " + message.payload().toString());

        switch (message.topicName()) {
            case MQTT_TOPIC_STANZA:
                handleStanza(message.payload().toString());
                break;

            default:
                break;
        }

        if (message.qosLevel() == MqttQoS.AT_LEAST_ONCE) {
            endpoint.publishAcknowledge(message.messageId());
        } else if (message.qosLevel() == MqttQoS.EXACTLY_ONCE) {
            endpoint.publishReceived(message.messageId());
        }
    }

    private void handleStanza(String text) {
        try {
            JsonObject o = new JsonObject(text);
            handleStanza(stanzaCodec.decode(o));
        } catch (Exception e) {
            if (e instanceof DecodeException) {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid json: " + e.getMessage()));
            }  else {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid message: " + e.getMessage()));
            }
        }
    }

    @Override
    public void write(Stanza stanza) {
        JsonObject o = stanzaCodec.encode(stanza);
        String text = o.encode();

        try {
            logger.info("send: " + text);
            endpoint.publish(MQTT_TOPIC_STANZA, Buffer.buffer(text), MqttQoS.EXACTLY_ONCE, true, true);
        } catch (Exception e) {
            logger.error("send failed, exception: " + e);
        }
    }
}