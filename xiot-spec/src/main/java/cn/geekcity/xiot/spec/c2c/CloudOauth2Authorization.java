package cn.geekcity.xiot.spec.c2c;

public class CloudOauth2Authorization {

    private String cloudId;
    private Oauth2Authorization oauth2Authorization;

    public String cloudId() {
        return cloudId;
    }

    public CloudOauth2Authorization cloudId(String cloudId) {
        this.cloudId = cloudId;
        return this;
    }

    public Oauth2Authorization oauth2Authorization() {
        return oauth2Authorization;
    }

    public CloudOauth2Authorization oauth2Authorization(Oauth2Authorization oauth2Authorization) {
        this.oauth2Authorization = oauth2Authorization;
        return this;
    }
}
