package cn.geekcity.xiot.crypto.curve25519;

import djb.Curve25519;

import java.security.SecureRandom;

public class Curve25519Util {

    private Curve25519Util() {
    }

    public static Curve25519Keypair generateKeyPair(int length) {
        byte[] privateKey = new byte[length];
        getSecureRandom().nextBytes(privateKey);

        byte[] publicKey = new byte[privateKey.length];
        Curve25519.keygen(publicKey, null, privateKey);

        return new Curve25519Keypair(publicKey, privateKey);
    }

    public static byte[] curve(byte[] a, byte[] B) {
        byte[] sharedSecret = new byte[a.length];
        Curve25519.curve(sharedSecret, a, B);
        return sharedSecret;
    }

    private static volatile SecureRandom secureRandom;

    public static SecureRandom getSecureRandom() {
        if (secureRandom == null) {
            synchronized(Curve25519Util.class) {
                if (secureRandom == null) {
                    secureRandom = new SecureRandom();
                }
            }
        }

        return secureRandom;
    }
}
