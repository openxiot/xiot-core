package cn.geekcity.xiot.resty.config.typedef.proxy.impl;

import cn.geekcity.xiot.resty.config.typedef.proxy.ProxyConfig;

public class ProxyConfigHttpImpl implements ProxyConfig {

    private final String host;
    private final int port;

    public ProxyConfigHttpImpl(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public Type type() {
        return Type.HTTP;
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }
}
