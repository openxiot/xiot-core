package cn.geekcity.xiot.spec.app.authorization.impl;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.AuthorizationType;

/**
 * @author ouyang
 */
public class AuthorizationEventbusImpl implements Authorization {

    private String address;

    public AuthorizationEventbusImpl(String address) {
        this.address = address;
    }

    public String address() {
        return address;
    }

    public AuthorizationEventbusImpl address(String address) {
        this.address = address;
        return this;
    }

    @Override
    public AuthorizationType type() {
        return AuthorizationType.EVENTBUS;
    }
}
