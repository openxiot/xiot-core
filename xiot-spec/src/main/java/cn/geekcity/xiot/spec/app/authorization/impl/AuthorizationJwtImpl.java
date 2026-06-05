package cn.geekcity.xiot.spec.app.authorization.impl;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.AuthorizationType;
import cn.geekcity.xiot.spec.jwt.Jwt;

/**
 * @author ouyang
 */
public class AuthorizationJwtImpl implements Authorization {

    private final Jwt jwt;

    public AuthorizationJwtImpl(Jwt jwt) {
        this.jwt = jwt;
    }

    public Jwt jwt() {
        return jwt;
    }

    @Override
    public AuthorizationType type() {
        return AuthorizationType.JWT;
    }
}
