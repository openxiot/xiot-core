package cn.geekcity.xiot.spec.app.authorization.impl;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.AuthorizationType;

/**
 * @author ouyang
 */
public class AuthorizationHttpImpl implements Authorization {

    private String url;

    public AuthorizationHttpImpl(String url) {
        this.url = url;
    }

    public String url() {
        return url;
    }

    public AuthorizationHttpImpl url(String url) {
        this.url = url;
        return this;
    }

    @Override
    public AuthorizationType type() {
        return AuthorizationType.HTTP;
    }
}
