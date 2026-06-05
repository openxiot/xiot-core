package cn.geekcity.xiot.crypto.curve25519;

import org.bouncycastle.util.encoders.Base64;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Curve25519UtilTest {

    @Test
    public void test() {
        Curve25519Keypair server = Curve25519Util.generateKeyPair(32);
        Curve25519Keypair client = Curve25519Util.generateKeyPair(32);

        byte[] clientSharedKey = Curve25519Util.curve(client.getPrivateKey(), server.getPublicKey());
        byte[] serverSharedKey = Curve25519Util.curve(server.getPrivateKey(), client.getPublicKey());

        String clientKey = Base64.toBase64String(clientSharedKey);
        String serverKey = Base64.toBase64String(serverSharedKey);

        System.out.println("ClientSharedKey: " + clientKey);
        System.out.println("ServerSharedKey: " + serverKey);

        assertEquals(clientKey, serverKey);
    }
}