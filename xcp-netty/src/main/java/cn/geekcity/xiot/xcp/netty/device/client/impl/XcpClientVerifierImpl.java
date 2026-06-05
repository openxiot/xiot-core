package cn.geekcity.xiot.xcp.netty.device.client.impl;

import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Keypair;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.common.authentication.CodecFactory;
import cn.geekcity.xiot.xcp.common.authentication.codec.impl.WebSocketBinaryFrameCodec;
import org.bouncycastle.util.encoders.Base64;

import java.io.IOException;

import cn.geekcity.xiot.crypto.bytes.Bytes;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Util;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyCreator;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyType;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.common.authentication.XcpSessionKey;
import cn.geekcity.xiot.xcp.netty.device.client.XcpClient;
import cn.geekcity.xiot.xcp.netty.device.client.XcpClientCipher;
import cn.geekcity.xiot.xcp.netty.device.client.XcpClientVerifier;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import org.slf4j.Logger;

/**
 * XcpClientVerifierImpl
 */
public class XcpClientVerifierImpl implements XcpClientVerifier {

    private static final String TAG = "XcpClientVerifier";
    private final Logger logger;
    private final XcpClient client;
    private final String version;
    private final XcpClientCipher cipher;
    private final XcpFrameCodecType frameCodecType;
    private final DataCodec codec;
    private final Curve25519Keypair keyPair;
    private byte[] sharedKey;
    private byte[] verifyKey;
    private byte[] sessionInfo;
    private final XcpClientHandler clientHandler;
    private XcpCompletedHandler<XcpSessionKey> handler;

    /**
     * construct client verifier
     * @param client client
     * @param frameCodecType type
     * @param logger logger
     * @param version version
     * @param cipher cipher
     * @param clientHandler handler
     */
    public XcpClientVerifierImpl(XcpClient client, XcpFrameCodecType frameCodecType, Logger logger, String version, XcpClientCipher cipher, XcpClientHandler clientHandler) {
        this.client = client;
        this.frameCodecType = frameCodecType;
        this.codec = CodecFactory.create(XcpFrameCodecType.CHACHA20_POLY1305);
        this.logger = logger;
        this.version = version;
        this.cipher = cipher;
        this.clientHandler = clientHandler;
        // A & a
        this.keyPair = Curve25519Util.generateKeyPair(32);
    }

    @Override
    public void start(XcpCompletedHandler<XcpSessionKey> handler) {
        this.handler = handler;
        this.initialize();
    }

    private void initialize() {
        client.sendQuery(new Initialize.Query(client.nextId(), version, cipher.getAuthenticationType().toString()),
                new XcpCompletedHandler<IQResult>() {
                    @Override
                    public void onSucceeded(IQResult value) {
                        verifyStart();
                    }

                    @Override
                    public void onFailed(IotError e) {
                        handler.onFailed(e);
                    }
                });
    }

    private void verifyStart() {
        // A
        String devicePublicKey = Base64.toBase64String(keyPair.getPublicKey());
        VerifyStart.Query query = new VerifyStart.Query(client.nextId(), devicePublicKey);

        client.sendQuery(query, new XcpCompletedHandler<IQResult>() {
            @Override
            public void onSucceeded(IQResult value) {
                VerifyStart.Result result = (VerifyStart.Result) value;

                // B & signature
                byte[] serverPublicKey = Base64.decode(result.publicKey());
                byte[] serverEncryptedSignature = Base64.decode(result.signature());

                // SharedKey
                sharedKey = Curve25519Util.curve(keyPair.getPrivateKey(), serverPublicKey);
                logger.debug("SharedKey: " + Base64.toBase64String(sharedKey));

                // VerifyKey
                verifyKey = XcpKeyCreator.create(sharedKey, XcpKeyType.SESSION_VERIFY_ENCRYPT_KEY);
                logger.debug("VerifyKey: " + Base64.toBase64String(verifyKey));

                // SessionInfo =  (A | B);
                sessionInfo = Bytes.join(keyPair.getPublicKey(), serverPublicKey);

                verifyFinish(serverEncryptedSignature);
            }

            @Override
            public void onFailed(IotError e) {
                logger.debug("VerifyFinish error: " + e.toString());
                handler.onFailed(e);
            }
        });
    }

    private void verifyFinish(byte[] serverEncryptedSignature) {
        byte[] serverSignature;

        try {
            serverSignature = codec.decode(verifyKey, "SV-Msg02", serverEncryptedSignature);
        } catch (Exception e) {
            handler.onFailed(new IotError(Status.SIGNATURE_INVALID, "server signature decode failed"));
            return;
        }

        if (!cipher.verify(sessionInfo, serverSignature)) {
            handler.onFailed(new IotError(Status.SIGNATURE_INVALID, "server signature verified failed"));
            return;
        }

        sign(cipher.sign(sessionInfo));
    }

    private void sign(byte[] plaintextSignature) {
        String signature;

        try {
            signature = Base64.toBase64String(codec.encode(verifyKey, "SV-Msg03", plaintextSignature, null));
        } catch (IOException e) {
            handler.onFailed(new IotError(Status.INTERNAL_ERROR, "internal error"));
            return;
        }

        String deviceId;
        String deviceType;

        try {
            deviceId = Base64.toBase64String(codec.encode(verifyKey, "SV-Msg03", client.did().getBytes(), null));
            deviceType = Base64.toBase64String(codec.encode(verifyKey, "SV-Msg03", client.type().getBytes(), null));
        } catch (IOException e) {
            handler.onFailed(new IotError(Status.INTERNAL_ERROR, "internal error"));
            return;
        }

//        final XcpFrameCodecType codec = XcpFrameCodecType.CHACHA20_POLY1305;
        VerifyFinish.Query query = new VerifyFinish.Query(client.nextId(), deviceId, deviceType, signature, frameCodecType.toInteger());

        client.sendQuery(query, new XcpCompletedHandler<IQResult>() {
            @Override
            public void onSucceeded(IQResult value) {
                XcpSessionKey key = new XcpSessionKey(frameCodecType,
                        XcpKeyCreator.create(sharedKey, XcpKeyType.DEVICE_TO_SERVER_KEY),
                        XcpKeyCreator.create(sharedKey, XcpKeyType.SERVER_TO_DEVICE_KEY)
                );
                handler.onSucceeded(key);
            }

            @Override
            public void onFailed(IotError e) {
                handler.onFailed(e);
            }
        });

        if (this.frameCodecType != XcpFrameCodecType.NOT_CRYPT) {
            byte[] inKey =  XcpKeyCreator.create(sharedKey, XcpKeyType.SERVER_TO_DEVICE_KEY);
            byte[] outKey = XcpKeyCreator.create(sharedKey, XcpKeyType.DEVICE_TO_SERVER_KEY);
            this.clientHandler.codec(new WebSocketBinaryFrameCodec(this.frameCodecType, inKey, outKey));
        }
    }
}