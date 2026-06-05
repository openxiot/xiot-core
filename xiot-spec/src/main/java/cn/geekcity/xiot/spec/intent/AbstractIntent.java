package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.status.AbstractStatus;

/**
 * @author ouyang
 */
public abstract class AbstractIntent extends AbstractStatus {

    private String did;
    private String token;
    private String cloudId;

    public AbstractIntent() {
    }

    public AbstractIntent(String did) {
        this.did = did;
    }

    public AbstractIntent(String did, String token) {
        this.did = did;
        this.token = token;
    }

    public AbstractIntent(String did, String token, String cloudId) {
        this.did = did;
        this.token = token;
        this.cloudId = cloudId;
    }

    public AbstractIntent(String did, AbstractStatus status) {
        super(status);
        this.did = did;
    }

    public AbstractIntent(String did, int status, String description) {
        super(status, description);
        this.did = did;
    }

    public String did() {
        return did;
    }

    public AbstractIntent did(String did) {
        this.did = did;
        return this;
    }

    public String token() {
        return token;
    }

    public AbstractIntent token(String token) {
        this.token = token;
        return this;
    }

    public String cloudId() {
        return cloudId;
    }

    public AbstractIntent cloudId(String cloudId) {
        this.cloudId = cloudId;
        return this;
    }

    public boolean cloudIdEmpty() {
        if (cloudId == null) {
            return true;
        }

        return cloudId.length() == 0;
    }

    public boolean isSelfPlatform() {
        return cloudIdEmpty();
    }

    public boolean is3rdPartyPlatform() {
        return ! cloudIdEmpty();
    }
}
