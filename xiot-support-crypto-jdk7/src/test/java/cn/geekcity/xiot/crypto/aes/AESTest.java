package cn.geekcity.xiot.crypto.aes;

import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.crypto.codec.impl.DataCodecAesImpl;
import org.bouncycastle.util.Arrays;
import org.bouncycastle.util.encoders.Base64;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AESTest {

    @Test
    public void test() throws IOException {
        String key = "5iY2jRkox1IqXsWz2eoi49u2ClCVj+2WE6kBA9gcDHc=";
        byte[] keyBytes = Base64.decode(key);

        DataCodec codec = new DataCodecAesImpl();

//        String plaintext = "{\"iq\":{\"id\":\"test#3\",\"type\":\"result\",\"method\":\"urn:xiot:verify-finish\"}}";
        String plaintext = "RQehyqiu9Vf4kn7jPuE+S6rxKvD5rVNlcYazTR/Cyfv+Y26uFUcIazzuaP7gToLISEDLLTilETEcFDeV9Qnu8sF7F5ubZLY1tGK9FMWet2c=";
        byte[] plaintextBytes = plaintext.getBytes();

        System.out.println("plaintext: " + plaintext);
        System.out.println("plaintextBytes: " + plaintextBytes.length);

        byte[] data = codec.encode(keyBytes, "", plaintextBytes);
        System.out.println("encode data length: " + data.length);
//        assertEquals(data.length, plaintextBytes.length + 20);

        String base64Data = Base64.toBase64String(data);
        System.out.println("base64 string: " + base64Data);
        byte[] data2 = Base64.decode(base64Data);

//        assertEquals(data2.length, plaintextBytes.length + 20);
        assertTrue(Arrays.constantTimeAreEqual(data, data2));

        byte[] plaintextBytes2 = codec.decode(keyBytes, "", data);
        String plaintext2 = new String(plaintextBytes2).trim();

        System.out.println("plaintextBytes2: " + plaintextBytes2.length);
        System.out.println("plaintext2: " + plaintext2);

        assertEquals(plaintext, plaintext2);
    }
}
