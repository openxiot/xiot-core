package cn.geekcity.xiot.resty.config.typedef.proxy.impl;

import cn.geekcity.xiot.resty.config.typedef.proxy.ProxyConfig;

public class ProxyConfigEventbusImpl implements ProxyConfig {

    private final String address;

    public ProxyConfigEventbusImpl(String address) {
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
