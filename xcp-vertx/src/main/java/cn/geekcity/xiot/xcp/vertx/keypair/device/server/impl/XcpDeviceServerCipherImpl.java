package cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Util;
import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.vertx.keypair.common.XcpLTPKGetter;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpDeviceServerCipher;
import io.vertx.core.Future;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

/**
 * @author ouyang
 */
public class XcpDeviceServerCipherImpl implements XcpDeviceServerCipher {

    private static final Logger logger = LoggerFactory.getLogger(XcpDeviceServerCipherImpl.class.getSimpleName());
    private final Ed25519Keypair server;
    private final XcpLTPKGetter getter;

    public XcpDeviceServerCipherImpl(byte[] seed, XcpLTPKGetter getter) {
        this.server = new Ed25519Keypair(seed);
        this.getter = getter;
    }

    @Override
    public byte[] sign(byte[] info) {
        return Ed25519Util.sign(server.getPrivateKey(), info);
    }

    @Override
    public Future<Void> verify(String deviceId, byte[] info, byte[] signature) {
        return getter.getDeviceLTPK(deviceId).compose(x -> verify(x, info, signature, deviceId));
    }

    @Override
    public Future<Void> verify(Urn type, byte[] info, byte[] signature, String did) {
        return getter.getTypeLTPK(type.toString()).compose(x -> verify(x, info, signature, did));
    }

//    @Override
//    public Future<Boolean> verify(int productId, int productVersion, byte[] info, byte[] signature) {
//        return getter.getProductLTPK(productId, productVersion).compose(x -> verify(x, info, signature));
//    }

    private Future<Void> verify(byte[] publicKey, byte[] info, byte[] signature, String did) {
        if (Ed25519Util.verify(publicKey, info, signature)) {
//            logger.info("verify signature succeed!, did=" + did);
//            logger.info("publicKey: " + Base64.toBase64String(publicKey));
//            logger.info("info: " + Base64.toBase64String(info));
//            logger.info("signature: " + Base64.toBase64String(signature));
            return Future.succeededFuture();
        }

        return Future.failedFuture(new IotError(Status.SIGNATURE_INVALID, "signature invalid"));
    }
}