package cn.geekcity.xiot.crypto.hkdf;

import org.bouncycastle.crypto.digests.SHA512Digest;
import org.bouncycastle.crypto.generators.HKDFBytesGenerator;
import org.bouncycastle.crypto.params.HKDFParameters;

import java.nio.charset.StandardCharsets;

public final class HKDF {

    private HKDF() {
    }

    /**
     *
     *  HKDF = HMAC-based Extract-and-Expand Key Derivation Function
     *
     *  HMAC
     *  - 密钥相关的哈希运算消息认证码（Hash-based Message Authentication Code）,
     *    HMAC运算利用哈希算法，以一个密钥和一个消息为输入，生成一个消息摘要作为输出。
     *
     * @param salt  salt
     * @param info  info
     * @param key  key
     * @return byte[]
     */
    public static byte[] digest(String salt, String info, byte[] key) {
        byte[] saltBytes = salt.getBytes(StandardCharsets.UTF_8);
        byte[] infoBytes = info.getBytes(StandardCharsets.UTF_8);

        HKDFBytesGenerator hkdf = new HKDFBytesGenerator(new SHA512Digest());
        hkdf.init(new HKDFParameters(key, saltBytes, infoBytes));

        byte[] outputKey = new byte[32];
        hkdf.generateBytes(outputKey, 0, 32);

        return outputKey;
    }
}
