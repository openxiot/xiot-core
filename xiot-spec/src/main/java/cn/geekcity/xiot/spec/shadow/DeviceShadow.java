package cn.geekcity.xiot.spec.shadow;

import java.util.Collection;
import java.util.List;

public class DeviceShadow {
    private String did;
    private Collection<Shadow> shadows;

    public DeviceShadow(String did, Collection<Shadow> shadows) {
        this.did = did;
        this.shadows = shadows;
    }

    public String did() {
        return did;
    }

    public DeviceShadow did(String did) {
        this.did = did;
        return this;
    }

    public Collection<Shadow> shadows() {
        return shadows;
    }

    public DeviceShadow shadows(List<Shadow> shadows) {
        this.shadows = shadows;
        return this;
    }
}
