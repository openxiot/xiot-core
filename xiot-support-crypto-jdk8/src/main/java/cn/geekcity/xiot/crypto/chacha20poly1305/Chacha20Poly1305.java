package cn.geekcity.xiot.crypto.chacha20poly1305;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Chacha20Poly1305 {

    public static byte[] decrypt(byte[] key, String nonce, byte[] encryptedData) {
        return decrypt(key, nonce.getBytes(StandardCharsets.UTF_8), encryptedData);
    }

    public static byte[] decrypt(byte[] key, byte[] nonce, byte[] encryptedData) {
        try {
            return Chacha20Poly1305Decoder.decode(key, nonce, encryptedData);
        } catch (IOException e) {
            return null;
        }
    }

    public static byte[] encrypt(byte[] key, String nonce, byte[] plaintext) {
        return encrypt(key, nonce.getBytes(StandardCharsets.UTF_8), plaintext);
    }

    public static byte[] encrypt(byte[] key, byte[] nonce, byte[] plaintext) {
        try {;
            return Chacha20Poly1305Encoder.encode(key, nonce, plaintext);
        } catch (IOException e) {
            return null;
        }
    }
}
