package cn.geekcity.xiot.crypto.ed25519;

import java.security.SecureRandom;

import net.i2p.crypto.eddsa.EdDSAPrivateKey;
import net.i2p.crypto.eddsa.EdDSAPublicKey;
import net.i2p.crypto.eddsa.spec.EdDSANamedCurveTable;
import net.i2p.crypto.eddsa.spec.EdDSAParameterSpec;
import net.i2p.crypto.eddsa.spec.EdDSAPrivateKeySpec;
import net.i2p.crypto.eddsa.spec.EdDSAPublicKeySpec;

public class Ed25519Keypair {

    private EdDSAPublicKey publicKey;
    private EdDSAPrivateKey privateKey;

    public Ed25519Keypair() {
        byte[] seed = new byte[32];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(seed);
        initialize(seed);
    }

    public Ed25519Keypair(byte[] seed) {
        initialize(seed);
    }

    private void initialize(byte[] seed) {
        EdDSAParameterSpec spec = EdDSANamedCurveTable.getByName("ed25519-sha-512");
        EdDSAPrivateKeySpec privateKeySpec = new EdDSAPrivateKeySpec(seed, spec);

        EdDSAPublicKeySpec pubKeySpec = new EdDSAPublicKeySpec(privateKeySpec.getA(), spec);
        publicKey = new EdDSAPublicKey(pubKeySpec);
        privateKey = new EdDSAPrivateKey(privateKeySpec);
    }

    public EdDSAPrivateKey getPrivateKey() {
        return privateKey;
    }

    public EdDSAPublicKey getPublicKey() {
        return publicKey;
    }

//    public byte[] getPrivateKeySeed() {
//        return privateKey.getSeed();
//    }

    public byte[] getPublicKeyBytes() {
        return publicKey.getAbyte();
    }
}