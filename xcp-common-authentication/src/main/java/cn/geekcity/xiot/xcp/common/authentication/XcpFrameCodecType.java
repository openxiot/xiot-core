package cn.geekcity.xiot.xcp.common.authentication;

/**
 * XcpFrameCodecType
 */
public enum XcpFrameCodecType {

    /**
     * undefined
     */
    UNDEFINED(-1),

    /**
     * not crypt
     */
    NOT_CRYPT(0),

    /**
     * chacha20 + poly1305
     */
    CHACHA20_POLY1305(1),

    /**
     * aes.hkdf + sha1
     */
    AES_HKDF_SHA1(2);

    private final int value;

    XcpFrameCodecType(int value) {
        this.value = value;
    }

    /**
     * from integer
     * @param value value
     * @return XcpFrameCodecType
     */
    public static XcpFrameCodecType from(int value) {
        for (XcpFrameCodecType v : values()) {
            if (v.value == value) {
                return v;
            }
        }

        return UNDEFINED;
    }


    /**
     * to integer value
     * @return value
     */
    public int toInteger() {
        return value;
    }
}
