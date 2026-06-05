package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.status.AbstractStatus;

/**
 * @author ouyang
 */
public class CheckTokenIntent extends AbstractIntent {

    public CheckTokenIntent() {
    }

    public CheckTokenIntent(String did) {
        super(did);
    }

    public CheckTokenIntent(String did, String token) {
        super(did, token);
    }

    public CheckTokenIntent(String did, AbstractStatus status) {
        super(did, status);
    }

    public CheckTokenIntent(String did, int status, String description) {
        super(did, status, description);
    }

    public CheckTokenIntent(String did, String token, int status, String description) {
        super(did, status, description);
        super.token(token);
    }

    @Override
    public CheckTokenIntent status(int status) {
        super.status(status);
        return this;
    }

    @Override
    public CheckTokenIntent description(String description) {
        super.description(description);
        return this;
    }
}
