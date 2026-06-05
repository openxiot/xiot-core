package cn.geekcity.xiot.spec.notice.owner;

/**
 * @author ouyang
 */
public enum OwnerNoticeType {

    /**
     * undefined
     */
    UNDEFINED("undefined"),

    /**
     * device added
     */
    DEVICE_ADDED("device-added"),

    /**
     * device removed
     */
    DEVICE_REMOVED("device-removed"),

    /**
     * device summary changed
     */
    DEVICE_SUMMARY_CHANGED("device-summary-changed"),

    /**
     * device somewhere changed
     */
    DEVICE_SOMEWHERE_CHANGED("device-somewhere-changed"),

    /**
     * device properties changed
     */
    DEVICE_PROPERTIES_CHANGED("device-properties-changed"),

    /**
     * device event occurred
     */
    DEVICE_EVENT_OCCURRED("device-event-occurred"),

    /**
     * ownership taken
     */
    OWNERSHIP_TAKEN("ownership-taken"),

    /**
     * ownership disclaimed
     */
    OWNERSHIP_DISCLAIMED("ownership-disclaimed"),

    /**
     * rule added
     */
    RULE_ADDED("rule-added"),

    /**
     * rule removed
     */
    RULE_REMOVED("rule-removed"),

    /**
     * rule changed
     */
    RULE_CHANGED("rule-changed"),

    /**
     * rule triggered
     */
    RULE_TRIGGERED("rule-triggered"),

    /**
     * rule executed
     */
    RULE_EXECUTED("rule-executed"),

    /**
     * home added
     */
    HOME_ADDED("home-added"),

    /**
     * space removed
     */
    HOME_REMOVED("home-removed"),

    /**
     * space changed
     */
    HOME_CHANGED("home-changed"),

    /**
     * space added
     */
    SPACE_ADDED("space-added"),

    /**
     * space removed
     */
    SPACE_REMOVED("space-removed"),

    /**
     * space changed
     */
    SPACE_CHANGED("space-changed"),
    ;

    private final String string;

    OwnerNoticeType(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static OwnerNoticeType of(String s) {
        for (OwnerNoticeType t : values()) {
            if (t.toString().equals(s)) {
                return t;
            }
        }

        return UNDEFINED;
    }
}
