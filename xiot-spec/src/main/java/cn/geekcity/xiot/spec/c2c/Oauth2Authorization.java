package cn.geekcity.xiot.spec.c2c;

public class Oauth2Authorization {
    private String userId;
    private String userName;
    private Oauth2AuthorizationState state;

    public String userId() {
        return userId;
    }

    public Oauth2Authorization userId(String userId) {
        this.userId = userId;
        return this;
    }

    public String userName() {
        return userName;
    }

    public Oauth2Authorization userName(String userName) {
        this.userName = userName;
        return this;
    }

    public Oauth2AuthorizationState state() {
        return state;
    }

    public Oauth2Authorization state(Oauth2AuthorizationState state) {
        this.state = state;
        return this;
    }
}
