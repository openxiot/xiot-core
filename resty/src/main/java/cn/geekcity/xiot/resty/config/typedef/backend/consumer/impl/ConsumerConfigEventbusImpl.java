package cn.geekcity.xiot.resty.config.typedef.backend.consumer.impl;

import cn.geekcity.xiot.resty.config.typedef.backend.consumer.ConsumerConfig;

public class ConsumerConfigEventbusImpl implements ConsumerConfig {

    private final String address;

    public ConsumerConfigEventbusImpl(String address) {
        this.address = address;
    }

    @Override
    public Type type() {
        return Type.EVENTBUS;
    }

    public String address() {
        return address;
    }
}
