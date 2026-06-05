package cn.geekcity.xiot.xcp.netty.device.client.impl;

import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import org.bouncycastle.util.Pack;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

import cn.geekcity.xiot.crypto.chacha20poly1305.Chacha20Poly1305Decoder;
import cn.geekcity.xiot.crypto.chacha20poly1305.Chacha20Poly1305Encoder;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageCodec;

/**
 * XcpBinaryCodec
 */
public class XcpBinaryCodecImpl extends ByteToMessageCodec<ByteBuf> implements XcpBinaryCodec {

    private static final String TAG = "XcpBinaryCodec";
    private static final int MAX_FREAME_SIZE = 1460;
    private static final int FIELD_LENGTH_SIZE = 2;
    private static final int CHACHA_SIGNATURE_SIZE = 16;
    private static final int AES_SIGNATURE_SIZE = 20;
    private int inCount = 0;
    private int outCount = 0;
    private final byte[] inKey;
    private final byte[] outKey;
    private final int signatureLength;
    private final int maxDataLength;
    private byte[] lastBytes;

    /**
     * construct XcpBinaryCodec
     * @param type frame codec type
     * @param inKey inKey
     * @param outKey outKey
     */
    public XcpBinaryCodecImpl(XcpFrameCodecType type, byte[] inKey, byte[] outKey) {
        this.inKey = inKey;
        this.outKey = outKey;
        this.signatureLength = (type == XcpFrameCodecType.CHACHA20_POLY1305 ? CHACHA_SIGNATURE_SIZE : AES_SIGNATURE_SIZE);
        this.maxDataLength = MAX_FREAME_SIZE - FIELD_LENGTH_SIZE - signatureLength;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) throws Exception {
        byte[] b = new byte[msg.readableBytes()];
        msg.readBytes(b);
        out.writeBytes(encrypt(b));
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        byte[] b = new byte[in.readableBytes()];
        in.readBytes(b);
        byte[] decrypted = decrypt(b);
        out.add(Unpooled.copiedBuffer(decrypted));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        super.exceptionCaught(ctx, cause);
        System.out.println(cause.toString());
    }

    /**
     * output = [length][encrypted data][signature]
     * [length] = [encrypted data + signature].length
     */
    @Override
    public byte[] encrypt(byte[] data) throws IOException {
//        System.out.println("encrypt: " + data.length);

        int offset = 0;
        ByteArrayOutputStream os = new ByteArrayOutputStream();

        while (offset < data.length) {
            short dataLength = (short) Math.min(data.length - offset, maxDataLength);
            byte[] plaintext;

            if (data.length == dataLength) {
                plaintext = data;
            }
            else {
                plaintext = new byte[dataLength];
                System.arraycopy(data, offset, plaintext, 0, dataLength);
            }

            offset += dataLength;

            // write length
            short length = (short)(dataLength + 16);
            byte[] lengthBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(length).array();
            os.write(lengthBytes);

            // write encrypted data & signature
            byte[] nonce = Pack.longToLittleEndian(outCount++);
            byte[] additionalBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(length).array();
            os.write(Chacha20Poly1305Encoder.encode(outKey, nonce, plaintext, additionalBytes));
        }

        return os.toByteArray();
    }

    /**
     * input = frame | frame | frame | ...
     * frame = [length][encrypted data][signature]
     * length = the length of encrypted data and signature, 2 bytes
     * signature = 16 or 20 bytes
     */
    @Override
    public byte[] decrypt(byte[] newBytes) throws IOException {
//        System.out.println("decrypt: " + newBytes.length);

        byte[] allBytes;

        //  allBytes = lastBytes + newBytes;
        if (lastBytes != null) {
            allBytes = new byte[lastBytes.length + newBytes.length];
            System.arraycopy(lastBytes, 0, allBytes, 0, lastBytes.length);
            System.arraycopy(newBytes, 0, allBytes, lastBytes.length, newBytes.length);
            lastBytes = null;
        }
        else {
            allBytes = newBytes;
        }

        int frames = allBytes.length / MAX_FREAME_SIZE;
        int lastFrameLength = allBytes.length % MAX_FREAME_SIZE;

        ByteArrayOutputStream os = new ByteArrayOutputStream();

        for (int i = 0; i < frames; ++i) {
            byte[] plainBytes = decrypt(allBytes, i * MAX_FREAME_SIZE, MAX_FREAME_SIZE);
            if (plainBytes == null) {
//                System.out.println("plainBytes is null");
                continue;
            }

            os.write(plainBytes);
        }

        if (lastFrameLength > 0) {
            byte[] plainBytes = decrypt(allBytes, allBytes.length - lastFrameLength, lastFrameLength);
            if (plainBytes != null) {
                os.write(plainBytes);
            }
            else {
                //  if last frame decrypt failed
                lastBytes = new byte[lastFrameLength];
                System.arraycopy(allBytes, allBytes.length - lastFrameLength, lastBytes, 0, lastFrameLength);
            }
        }

        return os.toByteArray();
    }

    private byte[] decrypt(byte[] bytes, int start, int length) {
//        System.out.println("decrypt a frame: " + length);

        if (! isValidFrame(bytes, start, length)) {
//            System.out.println("frame invalid, skip it");
            return null;
        }

        int cipherLength = length - FIELD_LENGTH_SIZE - signatureLength;
        byte[] lengthBytes = new byte[FIELD_LENGTH_SIZE];
        byte[] cipherBytes = new byte[cipherLength];
        byte[] mac = new byte[signatureLength];

        System.arraycopy(bytes, start, lengthBytes, 0, 2);
        System.arraycopy(bytes, start + 2, cipherBytes, 0, cipherLength);
        System.arraycopy(bytes, start + 2 + cipherLength, mac, 0, signatureLength);

        try {
            byte[] nonce = Pack.longToLittleEndian(inCount++);
            return Chacha20Poly1305Decoder.decode(inKey, nonce, cipherBytes, mac, lengthBytes);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean isValidFrame(byte[] bytes, int start, int length) {
        int low = bytes[start];
        int high = bytes[start + 1];
        int len = ((low & 0x00FF)) + ((high << 8) & 0xFF00);

        int cipherLength = length - FIELD_LENGTH_SIZE;

        return (len == cipherLength);
    }
}