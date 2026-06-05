package cn.geekcity.xiot.resty.config.typedef.backend.dispatcher.impl;

import cn.geekcity.xiot.resty.config.typedef.backend.dispatcher.DispatcherConfig;

public class DispatcherConfigEventbusImpl implements DispatcherConfig {

    private final String address;

    public DispatcherConfigEventbusImpl(String address) {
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
