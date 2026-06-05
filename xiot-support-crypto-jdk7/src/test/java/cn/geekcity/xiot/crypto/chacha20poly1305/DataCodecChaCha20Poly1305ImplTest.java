package cn.geekcity.xiot.crypto.chacha20poly1305;

import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.crypto.codec.impl.DataCodecChaCha20Poly1305Impl;
import org.bouncycastle.util.Arrays;
import org.bouncycastle.util.encoders.Base64;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DataCodecChaCha20Poly1305ImplTest {

    @Test
    public void test() throws IOException {
        String key = "5iY2jRkox1IqXsWz2eoi49u2ClCVj+2WE6kBA9gcDHc=";
        byte[] keyBytes = Base64.decode(key);

        DataCodec codec = new DataCodecChaCha20Poly1305Impl();

        String plaintext = "{\"iq\":{\"id\":\"test#3\",\"type\":\"result\",\"method\":\"urn:xiot:verify-finish\"}}";
        byte[] plaintextBytes = plaintext.getBytes();

        System.out.println("plaintext: " + plaintext);
        System.out.println("plaintextBytes: " + plaintextBytes.length);

        byte[] data = codec.encode(keyBytes, "SV-Msg02", plaintextBytes);
        System.out.println("encode data length: " + data.length);
        assertEquals(data.length, plaintextBytes.length + 16);

        String base64Data = Base64.toBase64String(data);
        byte[] data2 = Base64.decode(base64Data);

        assertEquals(data2.length, plaintextBytes.length + 16);
        assertTrue(Arrays.constantTimeAreEqual(data, data2));

        byte[] plaintextBytes2 = codec.decode(keyBytes, "SV-Msg02", data2);
        String plaintext2 = new String(plaintextBytes2);

        System.out.println("plaintextBytes2: " + plaintextBytes2.length);
        System.out.println("plaintext2: " + plaintext2);

        assertEquals(plaintext, plaintext2);
    }
}