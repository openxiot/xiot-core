package cn.geekcity.xiot.crypto.aes;

import org.bouncycastle.crypto.digests.SHA1Digest;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.Pack;

public class HMACKeyCreator {

    private HMACKeyCreator() {
    }

    public static byte[] create(KeyParameter macKey, byte[] additionalData, byte[] cipherText) {
        HMac hmac = new HMac(new SHA1Digest());
        hmac.init(macKey);

        if (additionalData != null) {
            hmac.update(additionalData, 0, additionalData.length);
            if (additionalData.length % 16 != 0) {
                int round = 16 - (additionalData.length % 16);
                hmac.update(new byte[round], 0, round);
            }
        }

        hmac.update(cipherText, 0, cipherText.length);

        if (cipherText.length % 16 != 0) {
            int round = 16 - (cipherText.length % 16);
            hmac.update(new byte[round], 0, round);
        }

        //additional data length
        byte[] additionalDataLength;
        if (additionalData != null) {
            additionalDataLength = Pack.longToLittleEndian(additionalData.length);
        } else {
            additionalDataLength = new byte[8];
        }

        hmac.update(additionalDataLength, 0, 8);
        byte[] cipherTextLength = Pack.longToLittleEndian(cipherText.length);
        hmac.update(cipherTextLength, 0, 8);

        byte[] calculatedMAC = new byte[hmac.getMacSize()];
        hmac.doFinal(calculatedMAC, 0);

        return calculatedMAC;
    }
}
