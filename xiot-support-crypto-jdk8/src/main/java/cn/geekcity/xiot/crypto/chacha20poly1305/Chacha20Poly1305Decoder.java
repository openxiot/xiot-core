package cn.geekcity.xiot.crypto.chacha20poly1305;

import org.bouncycastle.crypto.engines.ChaChaEngine;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;
import org.bouncycastle.util.Arrays;

import java.io.IOException;

public class Chacha20Poly1305Decoder {

    private Chacha20Poly1305Decoder() {
    }

    public static byte[] decode(byte[] key, byte[] nonce, byte[] encryptedData) throws IOException {
        return decode(key, nonce, encryptedData, null);
    }

    public static byte[] decode(byte[] key, byte[] nonce, byte[] encryptedData, byte[] additionalData) throws IOException {
        byte[] messageData = new byte[encryptedData.length - 16];
        byte[] authTagData = new byte[16];
        System.arraycopy(encryptedData, 0, messageData, 0, encryptedData.length - 16);
        System.arraycopy(encryptedData, encryptedData.length - 16, authTagData, 0, 16);
        return decode(key, nonce, messageData, authTagData, additionalData);
    }

    public static byte[] decode(byte[] key, byte[] nonce, byte[] cipherText, byte[] receivedMAC, byte[] additionalData) throws IOException {
        return decrypt(decoder(key, nonce), cipherText, receivedMAC, additionalData);
    }

    private static ChaChaEngine decoder(byte[] key, byte[] nonce) {
        ChaChaEngine engine = new ChaChaEngine(20);
        engine.init(false, new ParametersWithIV(new KeyParameter(key), nonce));
        return engine;
    }

    private static byte[] decrypt(ChaChaEngine engine, byte[] cipherText, byte[] receivedMAC, byte[] additionalData) throws IOException {
        KeyParameter macKey = Chacha20.initRecordMAC(engine);

        byte[] calculatedMAC = PolyKeyCreator.create(macKey, additionalData, cipherText);

        if (!Arrays.constantTimeAreEqual(calculatedMAC, receivedMAC)) {
            throw new IllegalArgumentException("MAC check failed");
        }

        byte[] output = new byte[cipherText.length];
        engine.processBytes(cipherText, 0, cipherText.length, output, 0);

        return output;
    }
}