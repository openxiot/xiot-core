package cn.geekcity.xiot.crypto.verify;

import cn.geekcity.xiot.crypto.bytes.Bytes;
import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.crypto.codec.impl.DataCodecChaCha20Poly1305Impl;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Keypair;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Util;
import cn.geekcity.xiot.crypto.ed25519.Ed25519Util;
import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyCreator;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyType;
import net.i2p.crypto.eddsa.EdDSAPrivateKey;
import net.i2p.crypto.eddsa.math.Curve;
import net.i2p.crypto.eddsa.math.GroupElement;
import net.i2p.crypto.eddsa.math.ScalarOps;
import org.bouncycastle.util.encoders.Base64;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

public class Server {

    private static final String deviceId = "device@10";
    private static final String deviceType = "urn:knowin-spec:device:gateway:00000001:know:insight:1 ";
    private static final String deviceSeed = "MC4zODQ5NaA1ODc4Njk1ODA2";
    private static final String serverSeed = "DNoF+1aAln/awDTGX4GRjfGsQd6/C8XC2m5ybjyQQ3E=";
    private final Ed25519Keypair deviceKeyPair;
    private final Ed25519Keypair serverKeyPair;

    private byte[] serverPublicKey;
    private byte[] serverPrivateKey;

    private byte[] sessionKey;
    private byte[] sessionInfo;

    private final DataCodec codec = new DataCodecChaCha20Poly1305Impl();

    public Server() throws Exception {
        byte[] deviceSeedBytes = Base64.decode(deviceSeed);
//        byte[] deviceSeedBytes = Curve25519Util.getSecureRandom().generateSeed(32);
        deviceKeyPair = new Ed25519Keypair(deviceSeedBytes);

        System.out.println("device public key : " + Base64.toBase64String(deviceKeyPair.getPublicKeyBytes()));
        System.out.println("device private key : " + Base64.toBase64String(deviceKeyPair.getPrivateKey().geta()));

        byte[] serverSeedBytes = Base64.decode(serverSeed);
//        byte[] serverSeedBytes = Curve25519Util.getSecureRandom().generateSeed(32);
        serverKeyPair = new Ed25519Keypair(serverSeedBytes);
        System.out.println("server public key : " + Base64.toBase64String(serverKeyPair.getPublicKeyBytes()));
        System.out.println("server private key : " + Base64.toBase64String(serverKeyPair.getPrivateKey().geta()));
    }

    public Ed25519Keypair deviceKeyPair() {
        return deviceKeyPair;
    }

    public Ed25519Keypair serverKeyPair() {
        return serverKeyPair;
    }

    public Map<String, Object> answerStart(Map<String, Object> input) throws Exception{
        System.out.println("---------answerStart--------");

        Map<String, Object> result = new HashMap<>();
        byte[] devicePublicKey = Base64.decode((String) input.get("publicKey"));

        //服务端密钥
        Curve25519Keypair sKeyPair = Curve25519Util.generateKeyPair(32);
//        serverPublicKey = sKeyPair.getPublicKey();
//        serverPrivateKey = sKeyPair.getPrivateKey();
        serverPublicKey = Base64.decode("2XQfDvZnuxAe7B7S48U0ajc+mGMThZiU6ekoy/iCcnU=");
        serverPrivateKey = Base64.decode("OF2N75Km5ep/x6Bd8Dlo1m5q1S26+41YYin+hbXkCXE=");
        System.out.println("server B: " + Base64.toBase64String(serverPublicKey));
        System.out.println("server b: " + Base64.toBase64String(serverPrivateKey));

        //sharedKey
        byte[] sharedKey = Curve25519Util.curve(serverPrivateKey, devicePublicKey);
        System.out.println("server sharedKey = " + Base64.toBase64String(sharedKey));

        //sessionKey
        sessionKey = XcpKeyCreator.create(sharedKey, XcpKeyType.SESSION_VERIFY_ENCRYPT_KEY);
        System.out.println("server sessionKey = " + Base64.toBase64String(sessionKey));

        //sessionInfo=( A | B )
        sessionInfo = Bytes.join(devicePublicKey, serverPublicKey);
        System.out.println("server sessionInfo = " + Base64.toBase64String(sessionInfo));

        //server signature
//        byte[] serverSignature = Ed25519Util.sign(serverKeyPair.getPrivateKey(), sessionInfo);
        byte[] serverSignature = engineSign(sessionInfo);
        System.out.println("server signature = " + Base64.toBase64String(serverSignature));

        test();

        //server encryptedSignature
        byte[] encryptedSignature = codec.encode(sessionKey, "SV-Msg02", serverSignature);
        System.out.println("server encryptedSignature = " + Base64.toBase64String(encryptedSignature));

        result.put("serverPublicKey", Base64.toBase64String(serverPublicKey));
        result.put("encryptedSignature", Base64.toBase64String(encryptedSignature));

        return result;
    }

    private byte[] engineSign(byte[] message) throws Exception {
        System.out.println("-----------------<sign start>-----------------");
        EdDSAPrivateKey key = serverKeyPair.getPrivateKey();
        Curve curve = key.getParams().getCurve();
        ScalarOps sc = key.getParams().getScalarOps();
        byte[] a = key.geta();

        // r = H(h_b,...,h_2b-1,M)
        MessageDigest digest = MessageDigest.getInstance("SHA-512");
        int b1 = key.getParams().getCurve().getField().getb();
        System.out.println("<sign> H.length : " + key.getH().length);
        digest.update(key.getH(), b1/8, b1/4 - b1/8);
        byte[] r = digest.digest(message);

        System.out.println("<sign> r : " + Base64.toBase64String(r));
        // r mod l
        // Reduces r from 64 bytes to 32 bytes
        r = sc.reduce(r);
        System.out.println("<sign> r.reduce : " + Base64.toBase64String(r));

        // R = rB
        GroupElement R = key.getParams().getB().scalarMultiply(r);
        byte[] Rbyte = R.toByteArray();
        System.out.println("<sign> R : " + Base64.toBase64String(Rbyte));

        // S = (r + H(Rbar,Abar,M)*a) mod l
        digest.update(Rbyte);
        digest.update(key.getAbyte());
        byte[] h = digest.digest(message);
        System.out.println("<sign> h : " + Base64.toBase64String(h));
        h = sc.reduce(h);
        System.out.println("<sign> h.reduce : " + Base64.toBase64String(h));
        byte[] S = sc.multiplyAndAdd(h, a, r);
        System.out.println("<sign> S : " + Base64.toBase64String(S));

        // R+S
        int b = curve.getField().getb();
        ByteBuffer out = ByteBuffer.allocate(b/4);
        out.put(Rbyte).put(S);
        System.out.println("-----------------<sign end>-----------------");
        return out.array();
    }

    public Map<String, Object> answerFinish(Map<String, Object> input) throws Exception{
        System.out.println("---------answerFinish--------");

        Map<String, Object> result = new HashMap<>();

        String encryptedDeviceId = (String) input.get("encryptedDeviceId");
        String encryptedDeviceType = (String) input.get("encryptedDeviceType");
        String encryptedSign = (String) input.get("encryptedSign");

        byte[] encSign = Base64.decode(encryptedSign);
        byte[] sign = codec.decode(sessionKey, "SV-Msg03", encSign);
        System.out.println("device sign = " + Base64.toBase64String(sign));

        if (Ed25519Util.verify(deviceKeyPair.getPublicKeyBytes(), sessionInfo, sign)){
            System.out.println("device signature verify successed!");
            byte[] deviceId = Base64.decode(encryptedDeviceId);
            byte[] did = codec.decode(sessionKey, "SV-Msg03", deviceId);
            System.out.println("did = " + new String(did, "GBK"));

            byte[] deviceType = Base64.decode(encryptedDeviceType);
            byte[] dtype = codec.decode(sessionKey, "SV-Msg03", deviceType);
            System.out.println("dtype = " + new String(dtype, "GBK"));
            result.put("msg", "success");
        } else {
            result.put("msg", "error");
        }

        return result;
    }

    private void test() {
//        System.out.println("----server test--------------");
//        Ed25519Keypair keyPair = new Ed25519Keypair(Base64.decode("MC4wMTQ0MDQ4OTQ5OTE1NzgyNjU="));
//        System.out.println("pk : " + Base64.toBase64String(keyPair.getPublicKeyBytes()));
//        System.out.println("sk : " + Base64.toBase64String(keyPair.getPrivateKey().geta()));
//
//        String sessionInfo = "FU/PQQizp7ul8j/fDbkD8SxCxiyRKjkPMcR1zZnSOV/99XbhCvtww7rK10yJU6uR/2N8Of+gxsW48hfENeZ4fA==";
//        byte[] sessionBytes = Base64.decode(sessionInfo);
//
//        byte[] sign = Ed25519Util.sign(keyPair.getPrivateKey(), sessionBytes);
//        System.out.println("sign : " + Base64.toBase64String(sign));
//
//        if (Ed25519Util.verify(keyPair.getPublicKeyBytes(), sessionBytes, sign)) {
//            System.out.println("server verify success");
//        } else {
//            System.out.println("server verify failed");
//        }
//
//        System.out.println("----server test finish-----------");
    }
}
