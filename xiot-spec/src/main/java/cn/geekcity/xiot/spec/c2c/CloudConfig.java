package cn.geekcity.xiot.spec.c2c;

public class CloudConfig {
    private String id;
    private String name;
    private String icon;
    private String introduction;
    private String url;
    private String eventUrl;
    private String createBy;
    private Long createAt;
    private Oauth2Config oauth2Config;
    private Oauth2Authorization oauth2Authorization;

    public String id() {
        return id;
    }

    public CloudConfig id(String id) {
        this.id = id;
        return this;
    }

    public String name() {
        return name;
    }

    public CloudConfig name(String name) {
        this.name = name;
        return this;
    }

    public String icon() {
        return icon;
    }

    public CloudConfig icon(String icon) {
        this.icon = icon;
        return this;
    }

    public String introduction() {
        return introduction;
    }

    public CloudConfig introduction(String introduction) {
        this.introduction = introduction;
        return this;
    }

    public String url() {
        return url;
    }

    public CloudConfig url(String url) {
        this.url = url;
        return this;
    }

    public String eventUrl() {
        return eventUrl;
    }

    public CloudConfig eventUrl(String eventUrl) {
        this.eventUrl = eventUrl;
        return this;
    }

    public String createBy() {
        return createBy;
    }

    public CloudConfig createBy(String createBy) {
        this.createBy = createBy;
        return this;
    }

    public Long createAt() {
        return createAt;
    }

    public CloudConfig createAt(Long createAt) {
        this.createAt = createAt;
        return this;
    }

    public Oauth2Config oauth2Config() {
        return oauth2Config;
    }

    public CloudConfig oauth2Config(Oauth2Config oauth2Config) {
        this.oauth2Config = oauth2Config;
        return this;
    }

    public Oauth2Authorization oauth2Authorization() {
        return oauth2Authorization;
    }

    public CloudConfig oauth2Authorization(Oauth2Authorization oauth2Authorization) {
        this.oauth2Authorization = oauth2Authorization;
        return this;
    }
}
