package cn.geekcity.xiot.xcp.vertx.keypair.common.authentication;

import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyCreator;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyType;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;

/**
 * XcpSessionKey
 */
public class XcpSessionKey {

    private final XcpFrameCodecType frameCodecType;
    private final byte[] deviceToServer;
    private final byte[] serverToDevice;

    /**
     * create session key
     * @param frameCodecType XcpFrameCodecType
     * @param sharedKey SharedKey
     * @return session key
     */
    public static XcpSessionKey create(XcpFrameCodecType frameCodecType, byte[] sharedKey) {
        byte[] d2s = XcpKeyCreator.create(sharedKey, XcpKeyType.DEVICE_TO_SERVER_KEY);
        byte[] s2d = XcpKeyCreator.create(sharedKey, XcpKeyType.SERVER_TO_DEVICE_KEY);
        return new XcpSessionKey(frameCodecType, d2s, s2d);
    }

    /**
     * XcpSessionKey
     * @param frameCodecType XcpFrameCodecType
     * @param deviceToServer deviceToServer key
     * @param serverToDevice serverToDevice key
     */
    public XcpSessionKey(XcpFrameCodecType frameCodecType, byte[] deviceToServer, byte[] serverToDevice) {
        this.frameCodecType = frameCodecType;
        this.deviceToServer = deviceToServer;
        this.serverToDevice = serverToDevice;
    }

    /**
     * get the frame codec type
     * @return frame codec type
     */
    public XcpFrameCodecType getFrameCodecType() {
        return frameCodecType;
    }

    /**
     * get key for device to serer
     * @return key
     */
    public byte[] getDeviceToServer() {
        return deviceToServer;
    }

    /**
     * get key for server to device
     * @return key
     */
    public byte[] getServerToDevice() {
        return serverToDevice;
    }
}