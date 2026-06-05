package cn.geekcity.xiot.xcp.vertx.keypair.common.authentication;

import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.crypto.codec.impl.DataCodecAesImpl;
import cn.geekcity.xiot.crypto.codec.impl.DataCodecChaCha20Poly1305Impl;
import cn.geekcity.xiot.crypto.codec.impl.DataCodecDefaultImpl;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;

/**
 * CodecFactory
 */
public class DataCodecFactory {

    /**
     * createCodec
     * @param type XcpFrameCodecType
     * @return codec
     */
    public static DataCodec create(XcpFrameCodecType type) {
        if (type == XcpFrameCodecType.CHACHA20_POLY1305) {
            return new DataCodecChaCha20Poly1305Impl();
        } else if (type == XcpFrameCodecType.AES_HKDF_SHA1) {
            return new DataCodecAesImpl();
        } else {
            return new DataCodecDefaultImpl();
        }
    }
}
