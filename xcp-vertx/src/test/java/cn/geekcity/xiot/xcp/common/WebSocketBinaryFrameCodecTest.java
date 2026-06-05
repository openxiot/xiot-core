package cn.geekcity.xiot.xcp.common;

import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.codec.impl.WebSocketBinaryFrameCodec;
import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import org.bouncycastle.util.encoders.Base64;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class WebSocketBinaryFrameCodecTest {

    @Test
    public void test() throws IOException {
        String inkey = "W88fzz4mAZlsmU0fP8FPtFjnv8xQVQWatEoeOnZqkJI=";
        byte[] inkeyBytes = Base64.decode(inkey);
        String outkey = "8nhGyRKdxzho89QgewmOGfrchbnHsGTXoODMHIaUnDs=";
        byte[] outkeyBytes = Base64.decode(outkey);

        String plaintext = "RQehyqiu9Vf4kn7jPuE+S6rxKvD5rVNlcYazTR/Cyfv+Y26uFUcIazzuaP7gToLISEDLLTilETEcFDeV9Qnu8sF7F5ubZLY1tGK9FMWet2c=";
        byte[] plaintextBytes = Base64.decode(plaintext);

        XcpBinaryCodec frameCodecserver = new WebSocketBinaryFrameCodec(XcpFrameCodecType.CHACHA20_POLY1305, inkeyBytes, outkeyBytes);
        XcpBinaryCodec frameCodecclient = new WebSocketBinaryFrameCodec(XcpFrameCodecType.CHACHA20_POLY1305, outkeyBytes, inkeyBytes);

        for (int i = 0; i < 5; i++) {
            byte[] en = frameCodecserver.encrypt(plaintextBytes);
            byte[] de = frameCodecclient.decrypt(en);

            String plaintext2 = Base64.toBase64String(de);

            assertEquals(plaintext, plaintext2);
        }
    }
}
