package cn.geekcity.xiot.crypto.hkdf.xcp;

import cn.geekcity.xiot.crypto.hkdf.HKDF;

public class XcpKeyCreator {

    private static final String SESSION_VERIFY_START_SALT = "Session-Verify-Encrypt-Salt";
    private static final String SESSION_VERIFY_START_INFO = "Session-Verify-Encrypt-Info";

    private static final String SESSION_SALT = "Session-Encryption-Salt";
    private static final String DEVICE_TO_SERVER = "Session-D2S-Encryption-Info";
    private static final String SERVER_TO_DEVICE = "Session-S2D-Encryption-Info";

    private XcpKeyCreator() {
    }

    public static byte[] create(byte[] k, XcpKeyType type) {
        byte[] d = null;

        switch (type) {
            case SESSION_VERIFY_ENCRYPT_KEY:
                d = HKDF.digest(SESSION_VERIFY_START_SALT, SESSION_VERIFY_START_INFO, k);
                break;

            case DEVICE_TO_SERVER_KEY:
                d = HKDF.digest(SESSION_SALT, DEVICE_TO_SERVER, k);
                break;

            case SERVER_TO_DEVICE_KEY:
                d = HKDF.digest(SESSION_SALT, SERVER_TO_DEVICE, k);
                break;

            default:
                break;
        }

        return d;
    }
}
