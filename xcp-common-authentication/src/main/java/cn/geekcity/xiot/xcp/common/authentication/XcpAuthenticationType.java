package cn.geekcity.xiot.xcp.common.authentication;

/**
 * XcpAuthenticationType
 */
public enum XcpAuthenticationType {

    /**
     * undefined
     */
    UNDEFINED("undefined"),

    /**
     * device id
     */
    DEVICE_ID("device-id"),

    /**
     * device type
     */
    DEVICE_TYPE("device-type");

    private final String string;

    XcpAuthenticationType(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    /**
     * from text
     * @param string string
     * @return AuthenticationType
     */
    public static XcpAuthenticationType from(String string) {
        for (XcpAuthenticationType v : values()) {
            if (v.toString().equals(string)) {
                return v;
            }
        }

        return UNDEFINED;
    }
}
