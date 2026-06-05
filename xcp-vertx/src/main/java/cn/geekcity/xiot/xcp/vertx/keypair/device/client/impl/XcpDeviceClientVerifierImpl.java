package cn.geekcity.xiot.xcp.vertx.keypair.device.client.impl;

import cn.geekcity.xiot.crypto.bytes.Bytes;
import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Keypair;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Util;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyCreator;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyType;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.DataCodecFactory;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.codec.impl.WebSocketBinaryFrameCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.XcpSessionKey;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClient;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClientCipher;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClientVerifier;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import org.bouncycastle.util.encoders.Base64;

import java.io.IOException;

/**
 * @author ouyang
 */
public class XcpDeviceClientVerifierImpl implements XcpDeviceClientVerifier {

    private static final String TAG = "XcpDeviceClientVerifier";
    private final Logger logger;

    private enum Stage {
        /**
         * initialize
         */
        INIT,

        /**
         * initialized
         */
        INITIALIZED,

        /**
         * verify started
         */
        VERIFY_STARTED,

        /**
         * verify finished
         */
        VERIFY_FINISHED,
    }

    private Stage stage = Stage.INIT;
    private final XcpDeviceClient client;
    private final String version;
    private final XcpDeviceClientCipher cipher;
    private final XcpFrameCodecType frameCodecType;
    private final DataCodec codec;
    private byte[] sharedKey;
    private byte[] verifyKey;
    private byte[] sessionInfo;

    public XcpDeviceClientVerifierImpl(
            Logger logger,
            XcpDeviceClient client,
            String version,
            XcpDeviceClientCipher cipher,
            XcpFrameCodecType frameCodecType
    ) {
        this.logger = logger;
        this.client = client;
        this.version = version;
        this.cipher = cipher;
        this.frameCodecType = frameCodecType;
        this.codec = DataCodecFactory.create(XcpFrameCodecType.CHACHA20_POLY1305);
    }

    @Override
    public Future<XcpSessionKey> start() {
        return initializationX()
                .compose(this::verifyStartX)
                .compose(this::verifyFinishX);
    }

    private Future<Curve25519Keypair> initializationX() {
        try {
            checkStage(Stage.INIT);
        } catch (IotError error) {
            return Future.failedFuture(error);
        }

        IQQuery query = new Initialize.Query(client.nextStanzaId(), version, cipher.authenticationType().toString());
        stage = Stage.INITIALIZED;
        return client.send(query).map(x -> Curve25519Util.generateKeyPair(32));
    }

    private Future<byte[]> verifyStartX(Curve25519Keypair keyPair) {
        try {
            checkStage(Stage.INITIALIZED);
        } catch (IotError error) {
            return Future.failedFuture(error);
        }

        // A
        String devicePublicKey = Base64.toBase64String(keyPair.getPublicKey());
        VerifyStart.Query query = new VerifyStart.Query(client.nextStanzaId(), devicePublicKey);
        stage = Stage.VERIFY_STARTED;
        return client.send(query).map(x -> this.parse(keyPair, (VerifyStart.Result)x));
    }

    private byte[] parse(Curve25519Keypair keyPair, VerifyStart.Result result) {
        // B & signature
        byte[] serverPublicKey = Base64.decode(result.publicKey());
        byte[] serverEncryptedSignature = Base64.decode(result.signature());

        // SharedKey
        sharedKey = Curve25519Util.curve(keyPair.getPrivateKey(), serverPublicKey);
        logger.info("SharedKey: " + Base64.toBase64String(sharedKey));

        // VerifyKey
        verifyKey = XcpKeyCreator.create(sharedKey, XcpKeyType.SESSION_VERIFY_ENCRYPT_KEY);
        logger.info("VerifyKey: " + Base64.toBase64String(verifyKey));

        // SessionInfo =  (A | B);
        sessionInfo = Bytes.join(keyPair.getPublicKey(), serverPublicKey);
        logger.info("sessionInfo: " + Base64.toBase64String(sessionInfo));

        return serverEncryptedSignature;
    }

    private Future<XcpSessionKey> verifyFinishX(byte[] serverEncryptedSignature) {
        try {
            checkStage(Stage.VERIFY_STARTED);
        } catch (IotError error) {
            return Future.failedFuture(error);
        }

        byte[] serverSignature;

        try {
            serverSignature = this.codec.decode(verifyKey, "SV-Msg02", serverEncryptedSignature);
        } catch (Exception e) {
            return Future.failedFuture(new IotError(Status.SIGNATURE_INVALID, "server signature decode failed"));
        }

        if (!cipher.verify(sessionInfo, serverSignature)) {
            return Future.failedFuture(new IotError(Status.SIGNATURE_INVALID, "server signature verified failed"));
        }

        try {
            return sendSignatureX(cipher.sign(sessionInfo));
        } catch (IotError e) {
            return Future.failedFuture(e);
        }
    }

    private Future<XcpSessionKey> sendSignatureX(byte[] plaintextSignature) {
        Promise<XcpSessionKey> promise = Promise.promise();

        String signature;

        try {
            signature = Base64.toBase64String(this.codec.encode(verifyKey, "SV-Msg03", plaintextSignature));
        } catch (IOException e) {
            return Future.failedFuture(new IotError(Status.INTERNAL_ERROR, "internal error: " + e));
        }

        String deviceId;
        String deviceType;

        try {
            deviceId = Base64.toBase64String(this.codec.encode(verifyKey, "SV-Msg03", client.did().getBytes()));
            deviceType = Base64.toBase64String(this.codec.encode(verifyKey, "SV-Msg03", client.type().getBytes()));
        } catch (IOException e) {
            return Future.failedFuture(new IotError(Status.INTERNAL_ERROR, "internal error: " + e));
        }

        XcpSessionKey sessionKey = XcpSessionKey.create(frameCodecType, sharedKey);

        VerifyFinish.Query query = new VerifyFinish.Query(client.nextStanzaId(), deviceId, deviceType, signature, frameCodecType.toInteger());
        stage = Stage.VERIFY_FINISHED;
        client.send(query)
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        IQ result = ar.result();
                        if (result instanceof VerifyFinish.Result) {
                            promise.complete(sessionKey);
                        } else if (result instanceof IQError) {
                            IQError error = (IQError) result;
                            promise.fail(new IotError(error.status(), error.description()));
                        } else {
                            promise.fail(new IotError(Status.INTERNAL_ERROR, result.getClass().getSimpleName()));
                        }
                    } else {
                        promise.fail(ar.cause());
                    }
                });

        if (this.frameCodecType != XcpFrameCodecType.NOT_CRYPT) {
            byte[] inKey = sessionKey.getServerToDevice();
            byte[] outKey = sessionKey.getDeviceToServer();
            this.client.frameCodec(new WebSocketBinaryFrameCodec(this.frameCodecType, inKey, outKey));
        }

        return promise.future();
    }

    private void checkStage(Stage stage) throws IotError {
        if (this.stage != stage) {
            throw new IotError(Status.STATUS_INVALID, "stage invalid");
        }
    }
}