package cn.geekcity.xiot.spec.registry.accesspoint.impl;

import cn.geekcity.xiot.spec.registry.accesspoint.AccessPoint;

import java.util.Objects;

public class AccessPointEventbus implements AccessPoint {

    private final String address;

    public AccessPointEventbus(String address) {
        this.address = address;
    }

    @Override
    public Type type() {
        return Type.EVENTBUS;
    }

    @Override
    public String toString() {
        return address;
    }

    public String address() {
        return address;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof AccessPointEventbus)) {
            return false;
        }

        AccessPointEventbus that = (AccessPointEventbus) o;
        return Objects.equals(address, that.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(address);
    }
}
