package cn.geekcity.xiot.xcp.vertx.keypair.common;

import io.vertx.core.Future;

public interface XcpLTPKGetter {

    Future<byte[]> getTypeLTPK(String deviceType);

//    Future<byte[]> getProductLTPK(int productId, int productVersion);

    Future<byte[]> getDeviceLTPK(String deviceId);
}
