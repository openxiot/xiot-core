package cn.geekcity.xiot.crypto.ed25519;

import net.i2p.crypto.eddsa.EdDSAEngine;
import net.i2p.crypto.eddsa.EdDSAPublicKey;
import net.i2p.crypto.eddsa.spec.EdDSANamedCurveTable;
import net.i2p.crypto.eddsa.spec.EdDSAParameterSpec;
import net.i2p.crypto.eddsa.spec.EdDSAPublicKeySpec;

import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;

public class Ed25519Util {

    private Ed25519Util() {
    }

    public static byte[] sign(PrivateKey privateKey, byte[] data)  {
        try {
            Signature sgr = new EdDSAEngine(MessageDigest.getInstance("SHA-512"));
            sgr.initSign(privateKey);
            sgr.update(data);
            return sgr.sign();
        } catch (NoSuchAlgorithmException | InvalidKeyException | SignatureException e){
            e.printStackTrace();
            return null;
        }
    }

    public static boolean verify(byte[] publicKey, byte[] data, byte[] signature) {
        EdDSAParameterSpec spec = EdDSANamedCurveTable.getByName("ed25519-sha-512");
        EdDSAPublicKeySpec pubKey = new EdDSAPublicKeySpec(publicKey, spec);
        PublicKey key = new EdDSAPublicKey(pubKey);

        try {
            Signature sgr = new EdDSAEngine(MessageDigest.getInstance("SHA-512"));
            sgr.initVerify(key);
            sgr.update(data);
            return sgr.verify(signature);
        } catch (NoSuchAlgorithmException | InvalidKeyException | SignatureException e) {
            e.printStackTrace();
            return false;
        }
    }
}