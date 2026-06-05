package cn.geekcity.xiot.spec.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;

public class JwtSecretsImpl implements Jwt {

    private final String algorithm;
    private final String key;
    private int expiresInSeconds;

    public JwtSecretsImpl(String key) {
        this(key, null, 0);
    }

    public JwtSecretsImpl(String key, String algorithm) {
        this(key, algorithm, 0);
    }

    public JwtSecretsImpl(String key, String algorithm, Integer expiresInSeconds) {
        this.key = key;
        this.algorithm = algorithm == null ? DEFAULT_SECRETS_SIGNATURE_ALGORITHM : algorithm;
        this.expiresInSeconds = expiresInSeconds == null ? 0 : expiresInSeconds;
    }

    @Override
    public Type type() {
        return Type.SECRETS;
    }

    @Override
    public String algorithm() {
        return algorithm;
    }

    @Override
    public int expiresInSeconds() {
        return expiresInSeconds;
    }

    @Override
    public JwtSecretsImpl expiresInSeconds(int expiresInSeconds) {
        this.expiresInSeconds = expiresInSeconds;
        return this;
    }

    public String key() {
        return key;
    }
}
