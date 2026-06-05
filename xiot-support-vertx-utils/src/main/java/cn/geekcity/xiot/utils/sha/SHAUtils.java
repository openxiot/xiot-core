package cn.geekcity.xiot.utils.sha;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class SHAUtils {

    public static String SHA256(final byte[] bytes) {
        return SHA(bytes, "SHA-256");
    }

    public static String SHA512(final byte[] bytes) {
        return SHA(bytes, "SHA-512");
    }

    private static String SHA(final byte[] bytes, final String strType) {
        String result = null;

        if (bytes != null && bytes.length > 0) {
            try {
                MessageDigest digest = MessageDigest.getInstance(strType);
                digest.update(bytes);

                byte[] byteBuffer = digest.digest();

                StringBuilder strHexString = new StringBuilder();

                for (byte aByteBuffer : byteBuffer) {
                    String hex = Integer.toHexString(0xff & aByteBuffer);
                    if (hex.length() == 1) {
                        strHexString.append('0');
                    }

                    strHexString.append(hex);
                }

                result = strHexString.toString();
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
            }
        }

        return result;
    }
}
