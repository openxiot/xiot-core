package cn.geekcity.xiot.crypto.codec.impl;

import cn.geekcity.xiot.crypto.aes.AESDecoder;
import cn.geekcity.xiot.crypto.aes.AESEncoder;
import cn.geekcity.xiot.crypto.codec.DataCodec;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class DataCodecAesImpl implements DataCodec {

    public DataCodecAesImpl() {
    }

    @Override
    public byte[] decode(byte[] key, String nonce, byte[] encryptedData) throws IOException {
        return decode(key, nonce.getBytes(StandardCharsets.UTF_8), encryptedData);
    }

    @Override
    public byte[] decode(byte[] key, String nonce, byte[] encryptedData, byte[] additionalData) throws IOException {
        return decode(key, nonce.getBytes(StandardCharsets.UTF_8), encryptedData, additionalData);
    }

    @Override
    public byte[] encode(byte[] key, String nonce, byte[] plaintext) throws IOException {
        return encode(key, nonce.getBytes(StandardCharsets.UTF_8), plaintext);
    }

    @Override
    public byte[] encode(byte[] key, String nonce, byte[] plaintext, byte[] additionalData) throws IOException {
        return encode(key, nonce.getBytes(StandardCharsets.UTF_8), plaintext, additionalData);
    }

    @Override
    public byte[] decode(byte[] key, byte[] nonce, byte[] encryptedData) throws IOException {
        return decode(key, nonce, encryptedData, null);
    }

    @Override
    public byte[] decode(byte[] key, byte[] nonce, byte[] encryptedData, byte[] additionalData) throws IOException {
        return AESDecoder.decode(key, encryptedData, additionalData);
    }

    @Override
    public byte[] encode(byte[] key, byte[] nonce, byte[] plaintext) throws IOException {
        return encode(key, nonce, plaintext, null);
    }

    @Override
    public byte[] encode(byte[] key, byte[] nonce, byte[] plaintext, byte[] additionalData) throws IOException {
        return AESEncoder.encode(key, plaintext, additionalData);
    }
}
