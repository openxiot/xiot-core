package cn.geekcity.xiot.spec.c2c;

public class Oauth2Config {
    private String clientId;
    private String clientSecret;
    private String authorizeUrl;
    private String callbackUrl;
    private String accessTokenUrl;
    private String refreshTokenUrl;
    private String grantType;
    private String scope;
    private String state;

    public String clientId() {
        return clientId;
    }

    public Oauth2Config clientId(String clientId) {
        this.clientId = clientId;
        return this;
    }

    public String clientSecret() {
        return clientSecret;
    }

    public Oauth2Config clientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
        return this;
    }

    public String authorizeUrl() {
        return authorizeUrl;
    }

    public Oauth2Config authorizeUrl(String authorizeUrl) {
        this.authorizeUrl = authorizeUrl;
        return this;
    }

    public String callbackUrl() {
        return callbackUrl;
    }

    public Oauth2Config callbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
        return this;
    }

    public String accessTokenUrl() {
        return accessTokenUrl;
    }

    public Oauth2Config accessTokenUrl(String accessTokenUrl) {
        this.accessTokenUrl = accessTokenUrl;
        return this;
    }

    public String refreshTokenUrl() {
        return refreshTokenUrl;
    }

    public Oauth2Config refreshTokenUrl(String refreshTokenUrl) {
        this.refreshTokenUrl = refreshTokenUrl;
        return this;
    }

    public String grantType() {
        return grantType;
    }

    public Oauth2Config grantType(String grantType) {
        this.grantType = grantType;
        return this;
    }

    public String scope() {
        return scope;
    }

    public Oauth2Config scope(String scope) {
        this.scope = scope;
        return this;
    }

    public String state() {
        return state;
    }

    public Oauth2Config state(String state) {
        this.state = state;
        return this;
    }
}
