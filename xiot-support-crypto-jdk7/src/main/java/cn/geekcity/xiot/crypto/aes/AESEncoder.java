package cn.geekcity.xiot.crypto.aes;

import org.bouncycastle.crypto.engines.AESEngine;
import org.bouncycastle.crypto.params.KeyParameter;

import java.io.IOException;

public class AESEncoder {

    private AESEncoder() {
    }

    public static byte[] encode(byte[] key, byte[] plaintext) throws IOException {
        return encode(key, plaintext, null);
    }

    public static byte[] encode(byte[] key, byte[] plaintext, byte[] additionalData) throws IOException {
        KeyParameter k = new KeyParameter(key);
        return encrypt(encoder(k), k, plaintext, additionalData);
    }

    private static AESEngine encoder(KeyParameter keyParameter) {
        AESEngine engine = new AESEngine();
        engine.init(true, keyParameter);
        return engine;
    }

    private static byte[] encrypt(AESEngine engine, KeyParameter keyParameter, byte[] plaintext, byte[] additionalData) {
        byte[] plaintextExt;
        byte[] cipherText;

        if (plaintext.length % 16 == 0) {
            plaintextExt = new byte[plaintext.length];
        } else {
            plaintextExt = new byte[(plaintext.length / 16 + 1) * 16];
        }

        cipherText = new byte[plaintextExt.length];

        System.arraycopy(plaintext, 0, plaintextExt, 0, plaintext.length);

        for (int i = 0; i < plaintextExt.length / 16; i++) {
            engine.processBlock(plaintextExt, i * 16, cipherText, i * 16);
        }

        byte[] calculatedMAC = HMACKeyCreator.create(keyParameter, additionalData, cipherText);

        byte[] ret = new byte[cipherText.length + 20];
        System.arraycopy(cipherText, 0, ret, 0, cipherText.length);
        System.arraycopy(calculatedMAC, 0, ret, cipherText.length, 20);

        return ret;
    }
}
