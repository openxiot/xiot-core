package cn.geekcity.xiot.crypto.hkdf.hap;

import cn.geekcity.xiot.crypto.hkdf.HKDF;

public class HapKeyCreator {

    private static final String PAIR_SETUP_ENCRYPT_SALT = "Pair-Setup-Encrypt-Salt";
    private static final String PAIR_SETUP_ENCRYPT_INFO = "Pair-Setup-Encrypt-Info";

    private static final String PAIR_SETUP_CONTROLLER_SALT = "Pair-Setup-Controller-Sign-Salt";
    private static final String PAIR_SETUP_CONTROLLER_INFO = "Pair-Setup-Controller-Sign-Info";

    private static final String PAIR_SETUP_ACCESSORY_SALT = "Pair-Setup-Accessory-Sign-Salt";
    private static final String PAIR_SETUP_ACCESSORY_INFO = "Pair-Setup-Accessory-Sign-Info";

    private static final String PAIR_VERIFY_ENCRYPT_SALT = "Pair-Verify-Encrypt-Salt";
    private static final String PAIR_VERIFY_ENCRYPT_INFO = "Pair-Verify-Encrypt-Info";

    private static final String CONTROL_SALT = "Control-Salt";
    private static final String ACCESSORY_TO_CONTROLLER  = "Control-Read-Encryption-Key";
    private static final String CONTROLLER_TO_ACCESSORY = "Control-Write-Encryption-Key";

    private HapKeyCreator() {
    }

    public static byte[] create(byte[] K, HapKeyType type) {
        byte[] d = null;

        switch (type) {
            case PAIR_SETUP_ENCRYPT_KEY:
                d = HKDF.digest(PAIR_SETUP_ENCRYPT_SALT, PAIR_SETUP_ENCRYPT_INFO, K);
                break;

            case PAIR_SETUP_CONTROLLER_SIGN_KEY:
                d = HKDF.digest(PAIR_SETUP_CONTROLLER_SALT, PAIR_SETUP_CONTROLLER_INFO, K);
                break;

            case PAIR_SETUP_ACCESSORY_SIGN_KEY:
                d = HKDF.digest(PAIR_SETUP_ACCESSORY_SALT, PAIR_SETUP_ACCESSORY_INFO, K);
                break;

            case PAIR_VERIFY_ENCRYPT_KEY:
                d = HKDF.digest(PAIR_VERIFY_ENCRYPT_SALT, PAIR_VERIFY_ENCRYPT_INFO, K);
                break;

            case ACCESSORY_TO_CONTROLLER_KEY:
                d = HKDF.digest(CONTROL_SALT, ACCESSORY_TO_CONTROLLER, K);
                break;

            case CONTROLLER_TO_ACCESSORY_KEY:
                d = HKDF.digest(CONTROL_SALT, CONTROLLER_TO_ACCESSORY, K);
                break;
        }

        return d;
    }
}
