package cn.geekcity.xiot.crypto.ed25519;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.bouncycastle.util.encoders.Base64;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

public class Ed25519UtilTest {

    @Test
    public void test() throws IOException, URISyntaxException {
        JsonObject o = getSampleData("/samples/1.json");
        String seed = o.getString("device-seed");
        JsonArray info = o.getJsonArray("session-info");
        JsonArray ltsk = o.getJsonArray("device-ltsk");
        JsonArray signature = o.getJsonArray("signature");

        byte[] seedBytes = Base64.decode(seed);
        Ed25519Keypair keyPair = new Ed25519Keypair(seedBytes);
        System.out.println("seed.length: " + seedBytes.length);
        System.out.println("privateKey.length: " + keyPair.getPrivateKey().geta().length);
        System.out.println("publicKey.length: " + keyPair.getPublicKeyBytes().length);

        checkLTSK(ltsk, keyPair);
        checkSignature(signature, Objects.requireNonNull(Ed25519Util.sign(keyPair.getPrivateKey(), getInfo(info))));
    }

    private byte[] getInfo(JsonArray info) {
        byte[] a = new byte[info.size()];
        int index = 0;

        for (Object o : info) {
            if (o instanceof String) {
                int v = Integer.valueOf((String) o, 16);
                a[index] = (byte) v;
            }
            else {
                throw new IllegalArgumentException("getInfo failed!");
            }
        }

        return a;
    }

    private void checkSignature(JsonArray signature, byte[] data) {
        JsonArray array = new JsonArray();

        for (byte b : data) {
//            String v = String.format("0x%02x", b);
            String v = String.format("%02x", b);
            array.add(v);
        }

        System.out.println("signature: " + signature.encodePrettily());
        System.out.println("array: " + array.encodePrettily());

      /*  if (! signature.equals(array)) {
            throw new IllegalArgumentException("checkSignature failed!");
        }*/
    }

    private void checkLTSK(JsonArray ltsk, Ed25519Keypair keyPair) {
        JsonArray array = new JsonArray();

        for (byte b : keyPair.getPrivateKey().geta()) {
//            String v = String.format("0x%02x", b);
            String v = String.format("%02x", b);
            array.add(v);
        }

        System.out.println("ltsk: " + ltsk.encodePrettily());
        System.out.println("array: " + array.encodePrettily());

        if (! ltsk.equals(array)) {
            throw new IllegalArgumentException("checkLTSK failed!");
        }
    }

    private JsonObject getSampleData(String resource) throws IOException, URISyntaxException {
        Path path = Paths.get(getClass().getResource(resource).toURI());
        File file = new File(path.toUri());
        if (file.isDirectory()) {
            throw new IllegalArgumentException("invalid file: " + resource);
        }

        return new JsonObject(new String(Files.readAllBytes(file.toPath())));
    }
}