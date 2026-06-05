package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.status.AbstractStatus;

/**
 * @author ouyang
 */
public class RemoveDeviceIntent extends AbstractIntent {

    public RemoveDeviceIntent() {
    }

    public RemoveDeviceIntent(String did) {
        super(did);
    }

    public RemoveDeviceIntent(String did, String token) {
        super(did, token);
    }

    public RemoveDeviceIntent(String did, AbstractStatus status) {
        super(did, status);
    }

    public RemoveDeviceIntent(String did, int status, String description) {
        super(did, status, description);
    }

    @Override
    public RemoveDeviceIntent status(int status) {
        super.status(status);
        return this;
    }

    @Override
    public RemoveDeviceIntent description(String description) {
        super.description(description);
        return this;
    }
}
