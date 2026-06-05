package cn.geekcity.xiot.crypto.codec.impl;

import cn.geekcity.xiot.crypto.codec.DataCodec;

import java.io.IOException;

/**
 * 默认的解析器，不做任何处理
 */
public class DataCodecDefaultImpl implements DataCodec {

    @Override
    public byte[] decode(byte[] key, String nonce, byte[] encryptedData) throws IOException {
        return encryptedData;
    }

    @Override
    public byte[] decode(byte[] key, String nonce, byte[] encryptedData, byte[] additionalData) throws IOException {
        return encryptedData;
    }

    @Override
    public byte[] encode(byte[] key, String nonce, byte[] plaintext) throws IOException {
        return plaintext;
    }

    @Override
    public byte[] encode(byte[] key, String nonce, byte[] plaintext, byte[] additionalData) throws IOException {
        return plaintext;
    }

    @Override
    public byte[] decode(byte[] key, byte[] nonce, byte[] encryptedData) throws IOException {
        return encryptedData;
    }

    @Override
    public byte[] decode(byte[] key, byte[] nonce, byte[] encryptedData, byte[] additionalData) throws IOException {
        return encryptedData;
    }

    @Override
    public byte[] encode(byte[] key, byte[] nonce, byte[] plaintext) throws IOException {
        return plaintext;
    }

    @Override
    public byte[] encode(byte[] key, byte[] nonce, byte[] plaintext, byte[] additionalData) throws IOException {
        return plaintext;
    }
}
