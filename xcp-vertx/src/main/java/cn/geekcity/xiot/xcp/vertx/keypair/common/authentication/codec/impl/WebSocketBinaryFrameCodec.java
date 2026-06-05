package cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.codec.impl;

import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.DataCodecFactory;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import org.bouncycastle.util.Pack;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * @author ouyang
 */
public class WebSocketBinaryFrameCodec implements XcpBinaryCodec {

//    private static final int CHACHA_SIGNATURE_SIZE = 16;
//    private static final int AES_SIGNATURE_SIZE = 20;
    private int inCount = 0;
    private int outCount = 0;
//    private final XcpFrameCodecType type;
    private final byte[] inKey;
    private final byte[] outKey;
//    private final int signatureLength;
    private final DataCodec codec;

    /**
     * WebSocketBinaryFrameCodec
     * @param type XcpFrameCodecType
     * @param inKey InKey
     * @param outKey OutKey
     */
    public WebSocketBinaryFrameCodec(XcpFrameCodecType type, byte[] inKey, byte[] outKey) {
        this.inKey = inKey;
        this.outKey = outKey;
        this.codec = DataCodecFactory.create(type);
//        this.type = type;
//        this.signatureLength = (type == XcpFrameCodecType.CHACHA20_POLY1305 ? CHACHA_SIGNATURE_SIZE : AES_SIGNATURE_SIZE);
    }

    /**
     * output = [length][encrypted data][signature]
     * [length] = [encrypted data + signature].length
     */
    @Override
    public byte[] encrypt(byte[] data) throws IOException {
        ByteArrayOutputStream os = new ByteArrayOutputStream();

        byte[] nonce = Pack.longToLittleEndian(outCount++);
        os.write(codec.encode(outKey, nonce, data, null));

        return os.toByteArray();
    }

    /**
     * input = frame | frame | frame | ...
     * frame = [length][encrypted data][signature]
     * length = the length of encrypted data and signature, 2 bytes
     * signature = 16 or 20 bytes
     */
    @Override
    public byte[] decrypt(byte[] bytes) {
//        if (bytes.length < signatureLength) {
//            return null;
//        }
//
//        int cipherLength = bytes.length - signatureLength;
//        byte[] cipherBytes = new byte[cipherLength];
//        byte[] mac = new byte[signatureLength];
//
//        System.arraycopy(bytes, 0, cipherBytes, 0, cipherLength);
//        System.arraycopy(bytes, cipherLength, mac, 0, signatureLength);

        try {
            byte[] nonce = Pack.longToLittleEndian(inCount++);
            return codec.decode(inKey, nonce, bytes, null);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}