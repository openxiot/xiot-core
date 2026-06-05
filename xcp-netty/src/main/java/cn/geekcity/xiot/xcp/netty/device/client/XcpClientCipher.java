package cn.geekcity.xiot.xcp.netty.device.client;

import cn.geekcity.xiot.xcp.common.authentication.XcpAuthenticationType;

/**
 * XcpClientCipher
 */
public interface XcpClientCipher {

//    static XcpClientCipher create(String did, XcpDeviceLTSKGetter getter, byte[] serverLTPK) {
//        return new XcpClientCipherImpl(did, getter, serverLTPK);
//    }

    /**
     * getAuthenticationType
     * @return AuthenticationType
     */
    XcpAuthenticationType getAuthenticationType();

    /**
     * signature data
     * @param info info to be signature
     * @return signature
     */
    byte[] sign(byte[] info);

    /**
     * verity signature
     * @param info data info
     * @param signature signature
     * @return ture or false
     */
    boolean verify(byte[] info, byte[] signature);
}