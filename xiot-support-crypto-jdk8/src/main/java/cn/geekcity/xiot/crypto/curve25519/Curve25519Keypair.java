package cn.geekcity.xiot.crypto.curve25519;

public class Curve25519Keypair {

    private final byte[] publicKey;
    private final byte[] privateKey;

    public Curve25519Keypair(byte[] publicKey, byte[] privateKey) {
        this.publicKey = publicKey;
        this.privateKey = privateKey;
    }

    public byte[] getPublicKey() {
        return publicKey;
    }

    public byte[] getPrivateKey() {
        return privateKey;
    }
}
