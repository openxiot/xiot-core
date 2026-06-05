package cn.geekcity.xiot.spec.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;

public class JwtEsImpl implements Jwt {

    private final String algorithm;
    private final String publicKey;
    private final String privateKey;
    private int expiresInSeconds;

    public JwtEsImpl(String publicKey, String privateKey) {
        this(publicKey, privateKey, null, 0);
    }

    public JwtEsImpl(String publicKey, String privateKey, String algorithm) {
        this(publicKey, privateKey, algorithm, 0);
    }

    public JwtEsImpl(String publicKey, String privateKey, String algorithm, Integer expiresInSeconds) {
        this.publicKey = publicKey;
        this.privateKey = privateKey;
        this.algorithm = algorithm == null ? DEFAULT_ES_SIGNATURE_ALGORITHM : algorithm;
        this.expiresInSeconds = expiresInSeconds == null ? 0 : expiresInSeconds;
    }

    @Override
    public Type type() {
        return Type.ES;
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
    public JwtEsImpl expiresInSeconds(int expiresInSeconds) {
        this.expiresInSeconds = expiresInSeconds;
        return this;
    }

    public String publicKey() {
        return publicKey;
    }

    public String privateKey() {
        return privateKey;
    }
}
