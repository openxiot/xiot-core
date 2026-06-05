package cn.geekcity.xiot.crypto.chacha20poly1305;

import org.bouncycastle.crypto.macs.Poly1305;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.Pack;

public class PolyKeyCreator {

    private PolyKeyCreator() {
    }

    public static byte[] create(KeyParameter macKey, byte[] additionalData, byte[] cipherText) {
        Poly1305 poly = new Poly1305();
        poly.init(macKey);

        if (additionalData != null) {
            poly.update(additionalData, 0, additionalData.length);
            if (additionalData.length % 16 != 0) {
                int round = 16 - (additionalData.length % 16);
                poly.update(new byte[round], 0, round);
            }
        }

        poly.update(cipherText, 0, cipherText.length);

        if (cipherText.length % 16 != 0) {
            int round = 16 - (cipherText.length % 16);
            poly.update(new byte[round], 0, round);
        }

        //additional data length
        byte[] additionalDataLength;
        if (additionalData != null) {
            additionalDataLength = Pack.longToLittleEndian(additionalData.length);
        } else {
            additionalDataLength = new byte[8];
        }

        poly.update(additionalDataLength, 0, 8);
        byte[] cipherTextLength = Pack.longToLittleEndian(cipherText.length);
        poly.update(cipherTextLength, 0, 8);

        byte[] calculatedMAC = new byte[poly.getMacSize()];
        poly.doFinal(calculatedMAC, 0);

        return calculatedMAC;
    }
}