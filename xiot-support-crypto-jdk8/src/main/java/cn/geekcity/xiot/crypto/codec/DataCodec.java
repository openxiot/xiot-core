package cn.geekcity.xiot.crypto.codec;

import java.io.IOException;

public interface DataCodec {

    byte[] decode(byte[] key, String nonce, byte[] encryptedData) throws IOException;

    byte[] decode(byte[] key, String nonce, byte[] encryptedData, byte[] additionalData) throws IOException;

    byte[] encode(byte[] key, String nonce, byte[] plaintext) throws IOException;

    byte[] encode(byte[] key, String nonce, byte[] plaintext, byte[] additionalData) throws IOException;

    byte[] decode(byte[] key, byte[] nonce, byte[] encryptedData) throws IOException;

    byte[] decode(byte[] key, byte[] nonce, byte[] encryptedData, byte[] additionalData) throws IOException;

    byte[] encode(byte[] key, byte[] nonce, byte[] plaintext) throws IOException;

    byte[] encode(byte[] key, byte[] nonce, byte[] plaintext, byte[] additionalData) throws IOException;
}
