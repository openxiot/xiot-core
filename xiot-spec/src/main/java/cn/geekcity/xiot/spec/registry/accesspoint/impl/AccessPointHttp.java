package cn.geekcity.xiot.spec.registry.accesspoint.impl;

import cn.geekcity.xiot.spec.registry.accesspoint.AccessPoint;

import java.util.Objects;

public class AccessPointHttp implements AccessPoint {

    private final String host;
    private final int port;

    public AccessPointHttp(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public Type type() {
        return Type.HTTP;
    }

    @Override
    public String toString() {
        return host + ":" + port;
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof AccessPointHttp)) {
            return false;
        }

        AccessPointHttp that = (AccessPointHttp) o;
        return port == that.port && Objects.equals(host, that.host);
    }

    @Override
    public int hashCode() {
        return Objects.hash(host, port);
    }
}
