package cn.geekcity.xiot.crypto.aes;

import org.bouncycastle.crypto.engines.AESEngine;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.Arrays;

import java.io.IOException;

public class AESDecoder {

    private AESDecoder() {
    }

    public static byte[] decode(byte[] key, byte[] encryptedData) throws IOException {
        return decode(key, encryptedData, null);
    }

    public static byte[] decode(byte[] key, byte[] encryptedData, byte[] additionalData) throws IOException {
        byte[] messageData = new byte[encryptedData.length - 20];
        byte[] authTagData = new byte[20];
        System.arraycopy(encryptedData, 0, messageData, 0, encryptedData.length - 20);
        System.arraycopy(encryptedData, encryptedData.length - 20, authTagData, 0, 20);
        return decode(key, messageData, authTagData, additionalData);
    }

    public static byte[] decode(byte[] key, byte[] cipherText, byte[] receivedMAC, byte[] additionalData) throws IOException {
        KeyParameter k = new KeyParameter(key);
        return decrypt(decoder(k), k, cipherText, receivedMAC, additionalData);
    }

    private static AESEngine decoder(KeyParameter keyParameter) {
        AESEngine engine = new AESEngine();
        engine.init(false, keyParameter);
        return engine;
    }

    private static byte[] decrypt(AESEngine engine, KeyParameter keyParameter, byte[] cipherText, byte[] receivedMAC, byte[] additionalData) throws IOException {
        byte[] calculatedMAC = HMACKeyCreator.create(keyParameter, additionalData, cipherText);

        if (!Arrays.constantTimeAreEqual(calculatedMAC, receivedMAC)) {
            throw new IllegalArgumentException("MAC check failed");
        }

        byte[] output = new byte[cipherText.length];

        if (cipherText.length < 16) {
            engine.processBlock(cipherText, 0, output, 0);
        } else {
            for (int i = 0; i < output.length / 16; i++) {
                engine.processBlock(cipherText, i * 16, output, i * 16);
            }
        }

        return output;
    }
}
