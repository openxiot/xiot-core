package cn.geekcity.xiot.xcp.crypto.examples;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import org.bouncycastle.util.encoders.Base64;

import java.util.UUID;

public class XcpKeyPairGenerator {

    public static void main(String[] arg) {
        Ed25519Keypair serverKey = new Ed25519Keypair();
        System.out.println("seed: " + Base64.toBase64String(serverKey.getPrivateKey().getSeed()));
        System.out.println("privateKey: " + Base64.toBase64String(serverKey.getPrivateKey().geta()));
        System.out.println("publicKey: " + Base64.toBase64String(serverKey.getPublicKey().getAbyte()));

        for (int i = 0; i < 10; ++i) {
            Ed25519Keypair deviceKey = new Ed25519Keypair();
            System.out.println("deviceId: " + UUID.randomUUID());
            System.out.println("seed: " +  Base64.toBase64String(deviceKey.getPrivateKey().getSeed()));
            System.out.println("privateKey: "+ Base64.toBase64String(deviceKey.getPrivateKey().geta()));
            System.out.println("publicKey: " + Base64.toBase64String(deviceKey.getPublicKey().getAbyte()));
        }
    }
}