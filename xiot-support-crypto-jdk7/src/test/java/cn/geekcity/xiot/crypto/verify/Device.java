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
import org.bouncycastle.util.encoders.Base64;
import org.junit.Assert;

import java.util.HashMap;
import java.util.Map;

public class Device {

    private static final String deviceId = "device11@1110";
    private static final String deviceType = "urn:knowin";

    private final Ed25519Keypair deviceKeyPair;
    private final Ed25519Keypair serverKeyPair;

    private byte[] devicePublicKey;
    private byte[] devicePrivateKey;

    private final DataCodec codec = new DataCodecChaCha20Poly1305Impl();

    public Device(Ed25519Keypair deviceKeyPair, Ed25519Keypair serverKeyPair) {
        this.deviceKeyPair = deviceKeyPair;
        this.serverKeyPair = serverKeyPair;
    }

    public Map<String, Object> startVerify(){
        System.out.println("---------startVerify--------");
        Map<String, Object> result = new HashMap<>();
        Curve25519Keypair dKeyPair = Curve25519Util.generateKeyPair(32);
//        devicePublicKey = dKeyPair.getPublicKey();
//        devicePrivateKey = dKeyPair.getPrivateKey();
        devicePublicKey = Base64.decode("Y+DxVVW/sOUxDoeJrQHAYSONg+h/Yh4YNtRZ4M/Z/jc=");
        devicePrivateKey = Base64.decode("4LM6rVjvP+BMhFXo8QsdxJUZQlCh76uITIk9xuvG9E4=");
        String dPubKey = Base64.toBase64String(devicePublicKey);
        System.out.println("device A = " + dPubKey);
        System.out.println("device a = " + Base64.toBase64String(devicePrivateKey));
        result.put("publicKey", dPubKey);
        return result;
    }

    public Map<String, Object> finishVerify(Map<String, Object> input) throws Exception{
        System.out.println("---------finishVerify--------");
        Map<String, Object> result = new HashMap<>();
        byte[] serverPublicKey = Base64.decode((String) input.get("serverPublicKey"));
        byte[] encryptedSignature = Base64.decode((String) input.get("encryptedSignature"));

        //device sharedkey
        byte[] sharedKey = Curve25519Util.curve(devicePrivateKey, serverPublicKey);
        System.out.println("device sharedkey = " + Base64.toBase64String(sharedKey));

        //sessionKey
        byte[] deviceSessionKey = XcpKeyCreator.create(sharedKey, XcpKeyType.SESSION_VERIFY_ENCRYPT_KEY);
        System.out.println("device sessionKey = " + Base64.toBase64String(deviceSessionKey));

        //sessionInfo ( A | B )
        byte[] sessionInfo = Bytes.join(devicePublicKey, serverPublicKey);
        System.out.println("device SessionInfo = " + Base64.toBase64String(sessionInfo));

        //encryptedDeviceId && encryptedDeviceType
        byte[] encryptedDeviceId = codec.encode(deviceSessionKey, "SV-Msg03", deviceId.getBytes());
        byte[] encryptedDeviceType = codec.encode(deviceSessionKey, "SV-Msg03", deviceType.getBytes());
        String encryptedDeviceIdstr = Base64.toBase64String(encryptedDeviceId);
        String encryptedDeviceTypestr = Base64.toBase64String(encryptedDeviceType);
        System.out.println("encrypted DeviceId = " + encryptedDeviceIdstr);
        System.out.println("encrypted DeviceType = " + encryptedDeviceTypestr);
        result.put("encryptedDeviceId", encryptedDeviceIdstr);
        result.put("encryptedDeviceType", encryptedDeviceTypestr);

        //解密服务器签名serverSignature
        byte[] serverSignature = codec.decode(deviceSessionKey, "SV-Msg02", encryptedSignature);
        System.out.println("解密服务器签名serverSignature = " + Base64.toBase64String(serverSignature));

//        byte[] jjjj = Ed25519.sign(serverKeyPair.getPrivateKey(), sessionInfo);
//        System.out.println("设备模拟服务签名：" + Base64.toBase64String(jjjj));
        if (Ed25519Util.verify(serverKeyPair.getPublicKeyBytes(), sessionInfo, serverSignature)){
            System.out.println("server signature verify successed!");
            byte[] sign = Ed25519Util.sign(deviceKeyPair.getPrivateKey(), sessionInfo);
            System.out.println("device sign = " + Base64.toBase64String(sign));
            byte[] encryptedSign = codec.encode(deviceSessionKey, "SV-Msg03", sign);
            String encryptedSignstr = Base64.toBase64String(encryptedSign);
            System.out.println("device encryptedSign = " + encryptedSignstr);
            result.put("encryptedSign", encryptedSignstr);
        }

        return result;
    }

    public void getFinishAnswer(Map<String, Object> input){
        System.out.println("---------getFinishAnswer--------");
        System.out.println((String) input.get("msg"));
        Assert.assertEquals(input.get("msg"), "success");
    }
}
