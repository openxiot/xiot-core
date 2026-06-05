package cn.geekcity.xiot.xcp.netty.device.server;

import cn.geekcity.xiot.spec.error.IotError;

/**
 * device ltpk getter
 */
public interface XcpLTPKGetter {

    /**
     * get ltpk by device type
     * @param deviceType device type
     * @return ltpk
     * @throws IotError error
     */
    byte[] getTypeLTPK(String deviceType) throws IotError;

//    byte[] getProductLTPK(int productId, int productVersion) throws XcpException;

    /**
     * get ltpk by device id
     * @param deviceId device id
     * @return ltpk
     * @throws IotError error
     */
    byte[] getDeviceLTPK(String deviceId) throws IotError;
}
