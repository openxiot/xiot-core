package cn.geekcity.xiot.xcp.netty.device.server.impl;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Util;
import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.xcp.netty.device.server.XcpLTPKGetter;
import cn.geekcity.xiot.xcp.netty.device.server.XcpServerCipher;
import org.bouncycastle.util.encoders.Base64;

/**
 * @author ouyang
 */
public class XcpServerCipherImpl implements XcpServerCipher {

    private final Ed25519Keypair server;
    private final XcpLTPKGetter getter;

    /**
     * construct cipher for server
     * @param seed seed
     * @param getter device ltpk getter
     */
    public XcpServerCipherImpl(byte[] seed, XcpLTPKGetter getter) {
        this.server = new Ed25519Keypair(seed);
        this.getter = getter;
    }

    @Override
    public byte[] sign(byte[] info) {
        return Ed25519Util.sign(server.getPrivateKey(), info);
    }

    @Override
    public boolean verify(String deviceId, byte[] info, byte[] signature) {
        try {
            byte[] bytes = getter.getDeviceLTPK(deviceId);
            return verify(bytes, info, signature);
        } catch (IotError e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean verify(DeviceType type, byte[] info, byte[] signature) {
        try {
            byte[] bytes = getter.getTypeLTPK(type.toString());
            return verify(bytes, info, signature);
        } catch (IotError e) {
            e.printStackTrace();
            return false;
        }
    }

//    @Override
//    public boolean verify(int productId, int productVersion, byte[] info, byte[] signature) {
//        try {
//            byte[] bytes = getter.getProductLTPK(productId, productVersion);
//            return verify(bytes, info, signature);
//        } catch (XcpException e) {
//            e.printStackTrace();
//            return false;
//        }
//    }

    private boolean verify(byte[] publicKey, byte[] info, byte[] signature) {
        if (Ed25519Util.verify(publicKey, info, signature)) {
            System.out.println("verify signature succeed!");
            System.out.println("publicKey: " + Base64.toBase64String(publicKey));
            System.out.println("info: " + Base64.toBase64String(info));
            System.out.println("signature: " + Base64.toBase64String(signature));
            return true;
        }

//        return Future.failedFuture(new XcpException(OperationStatus.SIGNATURE_INVALID, "signature invalid"));

        System.out.println("verify signature failed!");
        System.out.println("publicKey: " + Base64.toBase64String(publicKey));
        System.out.println("info: " +  Base64.toBase64String(info));
        System.out.println("signature: " + Base64.toBase64String(signature));
        return true;
    }
}