package cn.geekcity.xiot.spec.oauth2;

public class Oauth2Configuration extends Oauth2ClientConfiguration {

    private String redirectUrl;
    private String authorizeUrl;
    private String icon;
    private boolean available;

    public Oauth2Configuration(
            String platformId,
            String platformName,
            String clientId,
            String clientSecret,
            String callbackUrl,
            String accessTokenUrl,
            String profileUrl,
            String redirectUrl,
            String authorizeUrl,
            String icon,
            boolean available
    ) {
        super(platformId, platformName, clientId, clientSecret, callbackUrl, accessTokenUrl, profileUrl);
        this.redirectUrl = redirectUrl;
        this.authorizeUrl = authorizeUrl;
        this.icon = icon;
        this.available = available;
    }

    public String redirectUrl() {
        return redirectUrl;
    }

    public Oauth2Configuration redirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
        return this;
    }

    public String authorizeUrl() {
        return authorizeUrl;
    }

    public Oauth2Configuration authorizeUrl(String authorizeUrl) {
        this.authorizeUrl = authorizeUrl;
        return this;
    }

    public String icon() {
        return icon;
    }

    public Oauth2Configuration icon(String icon) {
        this.icon = icon;
        return this;
    }

    public boolean available() {
        return available;
    }

    public Oauth2Configuration available(boolean available) {
        this.available = available;
        return this;
    }
}
