package cn.geekcity.xiot.xcp.common.authentication.codec;

import java.io.IOException;

/**
 * @author ouyang
 */
public interface XcpBinaryCodec {

    /**
     * decrypt data
     * @param newBytes data to be decrypt
     * @return decrypted data
     * @throws IOException exception
     */
    byte[] decrypt(byte[] newBytes) throws IOException;

    /**
     * encrypt data
     * @param data data to be encrypt
     * @return encrypted data
     * @throws IOException exception
     */
    byte[] encrypt(byte[] data) throws IOException;
}
