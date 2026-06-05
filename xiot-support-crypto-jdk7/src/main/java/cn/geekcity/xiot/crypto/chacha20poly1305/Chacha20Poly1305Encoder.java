package cn.geekcity.xiot.crypto.chacha20poly1305;

import org.bouncycastle.crypto.engines.ChaChaEngine;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;
import org.bouncycastle.util.encoders.Base64;

import java.io.IOException;

public class Chacha20Poly1305Encoder {

    private Chacha20Poly1305Encoder() {
    }

    public static byte[] encode(byte[] key, byte[] nonce, byte[] plaintext) throws IOException {
        return encode(key, nonce, plaintext, null);
    }

    public static byte[] encode(byte[] key, byte[] nonce, byte[] plaintext, byte[] additionalData) throws IOException {
        return encrypt(encoder(key, nonce), plaintext, additionalData);
    }

    private static ChaChaEngine encoder(byte[] key, byte[] nonce) {
        ChaChaEngine engine = new ChaChaEngine(20);
        engine.init(true, new ParametersWithIV(new KeyParameter(key), nonce));
        return engine;
    }

    private static byte[] encrypt(ChaChaEngine engine, byte[] plaintext, byte[] additionalData) {
        KeyParameter macKey = Chacha20.initRecordMAC(engine);

        byte[] cipherText = new byte[plaintext.length];
        engine.processBytes(plaintext, 0, plaintext.length, cipherText, 0);

        byte[] calculatedMAC = PolyKeyCreator.create(macKey, additionalData, cipherText);

        byte[] ret = new byte[cipherText.length + 16];
        System.arraycopy(cipherText, 0, ret, 0, cipherText.length);
        System.arraycopy(calculatedMAC, 0, ret, cipherText.length, 16);

        System.out.println("cipherText: " + Base64.toBase64String(cipherText));
        System.out.println("calculatedMAC: " + Base64.toBase64String(calculatedMAC));

        return ret;
    }
}