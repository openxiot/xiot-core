package cn.geekcity.xiot.spec.app.event.impl;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.EventReceiverType;

/**
 * Author zhanghaitao039
 * create 2021/9/1 3:17 下午
 */
public class EventReceiverKafkaImpl implements EventReceiver {

    private String topic;

    private String bootstrapServers;

    public EventReceiverKafkaImpl(String topic, String bootstrapServers) {
        this.topic = topic;
        this.bootstrapServers = bootstrapServers;
    }

    public String topic() {
        return topic;
    }

    public EventReceiverKafkaImpl topic(String topic) {
        this.topic = topic;
        return this;
    }

    public String bootstrapServers() {
        return bootstrapServers;
    }

    public EventReceiverKafkaImpl bootstrapServers(String bootstrapServers) {
        this.bootstrapServers = bootstrapServers;
        return this;
    }

    @Override
    public EventReceiverType type() {
        return EventReceiverType.KAFKA;
    }
}
