package cn.geekcity.xiot.spec.ownership;

import cn.geekcity.xiot.spec.timestamp.UpsertTime;

public class Ownership extends UpsertTime {

    private String appId;
    private String ownerId;
    private String did;
    private String token;
    private String rootId;
    private String cloudId;

    public Ownership(String appId, String ownerId, String did, String token, String rootId, String cloudId) {
        this.appId = appId;
        this.ownerId = ownerId;
        this.did = did;
        this.token = token;
        this.rootId = rootId;
        this.cloudId = cloudId;
    }

    public String appId() {
        return appId;
    }

    public Ownership appId(String appId) {
        this.appId = appId;
        return this;
    }

    public String ownerId() {
        return ownerId;
    }

    public Ownership ownerId(String ownerId) {
        this.ownerId = ownerId;
        return this;
    }

    public String did() {
        return did;
    }

    public Ownership did(String did) {
        this.did = did;
        return this;
    }

    public String token() {
        return token;
    }

    public Ownership token(String token) {
        this.token = token;
        return this;
    }

    public String rootId() {
        return rootId;
    }

    public Ownership rootId(String rootId) {
        this.rootId = rootId;
        return this;
    }

    public String cloudId() {
        return cloudId;
    }

    public Ownership cloudId(String cloudId) {
        this.cloudId = cloudId;
        return this;
    }

    public boolean rootEquals(String other) {
        if (this.rootId == null) {
            return other == null;
        } else {
            return this.rootId.equals(other);
        }
    }
}
