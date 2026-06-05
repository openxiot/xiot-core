package cn.geekcity.xiot.spec.intent;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.status.AbstractStatus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public class GetChildrenIntent extends AbstractIntent {

    private final List<Device> children = new ArrayList<>();

    public GetChildrenIntent() {
    }

    public GetChildrenIntent(String did) {
        super(did);
    }

    public GetChildrenIntent(String did, String token) {
        super(did, token);
    }

    public GetChildrenIntent(String did, AbstractStatus status) {
        super(did, status);
    }

    public GetChildrenIntent(String did, int status, String description) {
        super(did, status, description);
    }

    public GetChildrenIntent(String did, Collection<Device> children) {
        super(did);

        if (children != null) {
            this.children.addAll(children);
        }
    }

    public List<Device> children() {
        return children;
    }

    public GetChildrenIntent children(Collection<Device> children) {
        this.children.clear();

        if (children != null) {
            this.children.addAll(children);
        }

        return this;
    }

    @Override
    public GetChildrenIntent status(int status) {
        super.status(status);
        return this;
    }

    @Override
    public GetChildrenIntent description(String description) {
        super.description(description);
        return this;
    }
}
