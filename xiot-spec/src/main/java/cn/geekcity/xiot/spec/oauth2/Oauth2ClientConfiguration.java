package cn.geekcity.xiot.spec.oauth2;

public class Oauth2ClientConfiguration {

    private String platformId;
    private String platformName;
    private String clientId;
    private String clientSecret;
    private String callbackUrl;
    private String accessTokenUrl;
    private String profileUrl;

    public Oauth2ClientConfiguration(
            String platformId,
            String platformName,
            String clientId,
            String clientSecret,
            String callbackUrl,
            String accessTokenUrl,
            String profileUrl
    ) {
        this.platformId = platformId;
        this.platformName = platformName;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.callbackUrl = callbackUrl;
        this.accessTokenUrl = accessTokenUrl;
        this.profileUrl = profileUrl;
    }

    public String platformId() {
        return platformId;
    }

    public Oauth2ClientConfiguration platformId(String platformId) {
        this.platformId = platformId;
        return this;
    }

    public String platformName() {
        return platformName;
    }

    public void platformName(String platformName) {
        this.platformName = platformName;
    }

    public String clientId() {
        return clientId;
    }

    public Oauth2ClientConfiguration clientId(String clientId) {
        this.clientId = clientId;
        return this;
    }

    public String clientSecret() {
        return clientSecret;
    }

    public Oauth2ClientConfiguration clientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
        return this;
    }

    public String callbackUrl() {
        return callbackUrl;
    }

    public Oauth2ClientConfiguration callbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
        return this;
    }

    public String accessTokenUrl() {
        return accessTokenUrl;
    }

    public Oauth2ClientConfiguration accessTokenUrl(String accessTokenUrl) {
        this.accessTokenUrl = accessTokenUrl;
        return this;
    }

    public String profileUrl() {
        return profileUrl;
    }

    public Oauth2ClientConfiguration profileUrl(String profileUrl) {
        this.profileUrl = profileUrl;
        return this;
    }
}
