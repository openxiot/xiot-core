package cn.geekcity.xiot.utils;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Author zhanghaitao039
 * create 2021/11/24 5:01 下午
 * 在dev环境产品数据库产品实例表中发现一行，种子和公私钥不匹配的数据，写了这个测试用例来检查
 * 该用例代码完全复制产品服务的秘钥产生代码，若数据库中存储结果和该用例结果不一致，则可认为数据错误
 */
public class ProductVersionLtpkVertifyTest {

    /**
     * 产品实例秘钥和种子对应性、正确性检查工具代码
     * 写到这里是因为java.util.Base64只有在jdk8之后才可以用
     * 使用方法：
     *  把数据库中seed字段复制到seed字段中，运行代码；
     *  若打印的公私钥和种子和数据库对应，则正确，否则数据存在错误。
     */
    @Test
    public void test() {
        String seed = "DNoF+1aAln/zwDTGX4GRjfGsQd6/C8XC2m5ybjyQQ3E=";
        byte[] deviceSeedBytes = java.util.Base64.getDecoder().decode(seed.getBytes(StandardCharsets.UTF_8));
        Ed25519Keypair keyPair = new Ed25519Keypair(deviceSeedBytes);
        String ltpk = new String(Base64.getEncoder().encode(keyPair.getPublicKeyBytes()), StandardCharsets.UTF_8);
        String ltsk = new String(Base64.getEncoder().encode(keyPair.getPrivateKey().geta()), StandardCharsets.UTF_8);
        String seedBase64 = new String(Base64.getEncoder().encode(deviceSeedBytes), StandardCharsets.UTF_8);

        System.out.println("ltpk : " + ltpk);
        System.out.println("ltsk : " + ltsk);
        System.out.println("seed : " + seedBase64);
    }
}
