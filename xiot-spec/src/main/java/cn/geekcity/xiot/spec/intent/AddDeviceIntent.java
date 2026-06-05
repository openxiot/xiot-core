package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.status.AbstractStatus;

/**
 * @author ouyang
 */
public class AddDeviceIntent extends AbstractIntent {

    private String rootId;

    public AddDeviceIntent() {
    }

    public AddDeviceIntent(String did) {
        super(did);
    }

    public AddDeviceIntent(String did, String token) {
        super(did, token);
    }

    public AddDeviceIntent(String did, String token, String rootId) {
        super(did, token);
        this.rootId = rootId;
    }

    public AddDeviceIntent(String did, AbstractStatus status) {
        super(did, status);
    }

    public AddDeviceIntent(String did, int status, String description) {
        super(did, status, description);
    }

    @Override
    public AddDeviceIntent status(int status) {
        super.status(status);
        return this;
    }

    @Override
    public AddDeviceIntent description(String description) {
        super.description(description);
        return this;
    }

    public String rootId() {
        return rootId;
    }

    public AddDeviceIntent rootId(String rootId) {
        this.rootId = rootId;
        return this;
    }
}
