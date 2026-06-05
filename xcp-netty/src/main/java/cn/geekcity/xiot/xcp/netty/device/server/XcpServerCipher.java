package cn.geekcity.xiot.xcp.netty.device.server;

import cn.geekcity.xiot.spec.definition.urn.DeviceType;

/**
 * XcpServerCipher
 */
public interface XcpServerCipher {

    /**
     * signature
     * @param info data info
     * @return signature value
     */
    byte[] sign(byte[] info);

    /**
     * verity signature
     * @param deviceId device id
     * @param info data info
     * @param signature signature
     * @return true or false
     */
    boolean verify(String deviceId, byte[] info, byte[] signature);

    /**
     * verity signature
     * @param deviceType device type
     * @param info data info
     * @param signature signature
     * @return ture or false
     */
    boolean verify(DeviceType deviceType, byte[] info, byte[] signature);

//    boolean verify(int productId, int productVersion, byte[] info, byte[] signature);
}