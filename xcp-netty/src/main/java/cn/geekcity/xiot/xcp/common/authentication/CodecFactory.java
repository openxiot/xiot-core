package cn.geekcity.xiot.xcp.common.authentication;

import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.crypto.codec.impl.DataCodecAesImpl;
import cn.geekcity.xiot.crypto.codec.impl.DataCodecChaCha20Poly1305Impl;
import cn.geekcity.xiot.crypto.codec.impl.DataCodecDefaultImpl;

/**
 * CodecFactory
 */
public class CodecFactory {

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
