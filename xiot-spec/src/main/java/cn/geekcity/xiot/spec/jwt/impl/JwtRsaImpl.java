package cn.geekcity.xiot.spec.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;

public class JwtRsaImpl implements Jwt {

    private final String algorithm;
    private final String publicKey;
    private final String privateKey;
    private int expiresInSeconds;

    public JwtRsaImpl(String publicKey, String privateKey) {
        this(publicKey, privateKey, null, 0);
    }

    public JwtRsaImpl(String publicKey, String privateKey, String algorithm) {
        this(publicKey, privateKey, algorithm, 0);
    }

    public JwtRsaImpl(String publicKey, String privateKey, String algorithm, Integer expiresInSeconds) {
        this.publicKey = publicKey;
        this.privateKey = privateKey;
        this.algorithm = algorithm == null ? DEFAULT_RSA_SIGNATURE_ALGORITHM : algorithm;
        this.expiresInSeconds = expiresInSeconds == null ? 0 : expiresInSeconds;
    }

    @Override
    public Type type() {
        return Type.RSA;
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
    public JwtRsaImpl expiresInSeconds(int expiresInSeconds) {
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
