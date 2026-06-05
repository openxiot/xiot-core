package cn.geekcity.xiot.xcp.keypair;

import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

/**
 * 在org.bouncycastle:bcprov-jdk15on库中，版本1.55及其以上版本，加密后的密文和1.55以下版本不一样。
 * typescript: @stablelib/chacha20poly1305
 *      和1.55以下版本的chacha20poly1305的实现相同，需要使用1.55以下版本的chacha20poly1305库。
 */
public class Chacha20Poly1305Test {

    private Logger logger = LoggerFactory.getLogger(Chacha20Poly1305Test.class);

    @Test
    public void test() throws IOException {
//        String key = "wffaBw7+vSPBu6cwaYZlO4iig1XzUPZfEkFMeErONPE=";
//        String nonce = "SV-Msg02";
//        String signature = "TIgVnQ6hbePBL3wmnuCZsgRlnw8fecJZaP3xWns98OquC+gmVcJZqFvS//STf2W2Ni6d3KZjiMfmrw0dD7TyAQ==";
//        String encryptedSignature = "e+ym/OduHjcrzAJ+buGHAqSa7eQqGAjCT0VBlE7MHeB+xG8BMzh54nNGHUX2DmMN1fkxuy+BQidBkg21Orvev9+E0K7reYt4KfZk3VxtYWI=";
//        BaseCodec codec = CodecFactory.create(XcpFrameCodecType.CHACHA20_POLY1305);
//        String encryptedSignatureNew = Base64.toBase64String(codec.encode(Base64.decode(key), nonce, Base64.decode(signature)));
//
//        logger.info("key                   : " + key);
//        logger.info("nonce                 : " + nonce);
//        logger.info("signature             : " + signature);
//        logger.info("encryptedSignature    : " + encryptedSignature);
//        logger.info("encryptedSignatureNew : " + encryptedSignatureNew);
//
//        assertEquals(encryptedSignature, encryptedSignatureNew);
    }
}
