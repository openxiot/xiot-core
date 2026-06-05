package cn.geekcity.xiot.spec.notice.device;

/**
 * @author ouyang
 */
public enum DeviceNoticeType {

    /**
     * undefined
     */
    UNDEFINED("undefined"),

    /**
     * properties changed
     */
    PROPERTIES_CHANGED("properties-changed"),

    /**
     * property changed
     */
    PROPERTY_CHANGED("property-changed"),

    /**
     * event occurred
     */
    EVENT_OCCURRED("event-occurred"),

    /**
     * accesskey-changed
     */
    ACCESSKEY_CHANGED("accesskey-changed"),

    /**
     * children removed
     */
    CHILDREN_REMOVED("children-removed"),

    /**
     * children added
     */
    CHILDREN_ADDED("children-added"),

    /**
     * root active
     */
    ROOT_ACTIVE("root-active"),

    /**
     * root active
     */
    ROOT_INACTIVE("root-inactive"),

    /**
     * device summary changed
     */
    SUMMARY_CHANGED("summary-changed");

    private final String string;

    DeviceNoticeType(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static DeviceNoticeType of(String s) {
        for (DeviceNoticeType t : values()) {
            if (t.toString().equals(s)) {
                return t;
            }
        }

        return UNDEFINED;
    }
}
