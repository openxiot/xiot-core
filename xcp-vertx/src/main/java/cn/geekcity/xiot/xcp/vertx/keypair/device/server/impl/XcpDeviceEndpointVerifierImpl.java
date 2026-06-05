package cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl;

import cn.geekcity.xiot.crypto.bytes.Bytes;
import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Keypair;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Util;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyCreator;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyType;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.DataCodecFactory;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.common.authentication.XcpAuthenticationType;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.XcpSessionKey;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpDeviceEndpointVerifier;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpDeviceServerCipher;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import org.bouncycastle.util.encoders.Base64;

import java.io.IOException;
import java.util.Arrays;

/**
 * @author ouyang
 */
public class XcpDeviceEndpointVerifierImpl implements XcpDeviceEndpointVerifier {

    private static final Logger logger = LoggerFactory.getLogger(XcpDeviceEndpointVerifierImpl.class.getSimpleName());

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
    private String version;
    private XcpAuthenticationType authentication;
    private final XcpDeviceServerCipher cipher;
    private byte[] sharedKey;
    private byte[] verifyKey;
    private byte[] sessionInfo;
    private XcpSessionKey key;
    private String deviceId;
    private Summary summary;
    private final DataCodec codec;

    public XcpDeviceEndpointVerifierImpl(XcpDeviceServerCipher cipher) {
        this.cipher = cipher;
        this.key = new XcpSessionKey(XcpFrameCodecType.NOT_CRYPT, null, null);
        this.codec = DataCodecFactory.create(XcpFrameCodecType.CHACHA20_POLY1305);
    }

    @Override
    public Initialize.Result handle(Initialize.Query query) throws IotError {
        checkStage(Stage.INIT);
        if (query.version() == null) {
            throw new IotError(Status.VERSION_NOT_FOUND, "version not found");
        }

        if (query.authentication() == null) {
            throw new IotError(Status.AUTHENTICATION_NOT_FOUND, "authentication not found");
        }

        this.version = query.version();
        this.authentication = XcpAuthenticationType.from(query.authentication());

        if (this.authentication == XcpAuthenticationType.UNDEFINED) {
            throw new IotError(Status.AUTHENTICATION_NOT_FOUND, "authentication not support");
        }

        stage = Stage.INITIALIZED;
        return query.result();
    }

    @Override
    public VerifyStart.Result handle(VerifyStart.Query query) throws IotError {
        checkStage(Stage.INITIALIZED);

        if (query.publicKey() == null) {
            throw new IotError(Status.PUBLIC_KEY_NOT_FOUND, "publicKey not found");
        }

        // A
        byte[] devicePublicKey = Base64.decode(query.publicKey());

        // B & b
        Curve25519Keypair keyPair = Curve25519Util.generateKeyPair(32);

        // SharedKey
        sharedKey = Curve25519Util.curve(keyPair.getPrivateKey(), devicePublicKey);
        logger.info("SharedKey: " + Base64.toBase64String(sharedKey));

        // VerifyKey
        verifyKey = XcpKeyCreator.create(sharedKey, XcpKeyType.SESSION_VERIFY_ENCRYPT_KEY);
        logger.info("VerifyKey: " + Base64.toBase64String(verifyKey));

        // SessionInfo =  (A | B);
        sessionInfo = Bytes.join(devicePublicKey, keyPair.getPublicKey());
        logger.info("sessionInfo: " + Base64.toBase64String(sessionInfo));

        byte[] signature = cipher.sign(sessionInfo);
        logger.info("serverSignature: " + Base64.toBase64String(signature));

        // signature
        byte[] encryptedSignature;

        try {
            encryptedSignature = this.codec.encode(verifyKey, "SV-Msg02", signature);
            logger.info("serverEncryptedSignature: " + Base64.toBase64String(encryptedSignature));
        } catch (IOException e) {
            throw new IotError(Status.INTERNAL_ERROR, "internal error: " + e);
        }

//        logger.info("encryptedServerSignature.length: " + encryptedSignature.length);
//        logger.info("encryptedServerSignature: " + Base64.toBase64String(encryptedSignature));

        stage = Stage.VERIFY_STARTED;
        return query.result(Base64.toBase64String(keyPair.getPublicKey()), Base64.toBase64String(encryptedSignature));
    }

    @Override
    public Future<VerifyFinish.Result> handle(VerifyFinish.Query query) {
        Promise<VerifyFinish.Result> promise = Promise.promise();

        try {
            checkStage(Stage.VERIFY_STARTED);

            if (query.deviceId() == null) {
                throw new IotError(Status.DEVICE_ID_NOT_EXIST, "deviceId not exist");
            }

            if (query.deviceType() == null) {
                throw new IotError(Status.DEVICE_ID_NOT_EXIST, "deviceType not exist");
            }

            if (query.signature() == null) {
                throw new IotError(Status.SIGNATURE_NOT_FOUND, "signature not found");
            }

            byte[] signature;
            String deviceId;
            Urn type;
            XcpFrameCodecType frameCodecType = XcpFrameCodecType.from(query.codec());
//            this.codec = CodecFactory.create(frameCodecType);

            try {
                deviceId = new String(this.codec.decode(verifyKey, "SV-Msg03", Base64.decode(query.deviceId())));
            } catch (IOException e) {
                throw new IotError(Status.DEVICE_ID_INVALID, "did decode error: " + e);
            }

            try {
                String deviceType = new String(this.codec.decode(verifyKey, "SV-Msg03", Base64.decode(query.deviceType())));
                type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), deviceType);
                logger.info("deviceId: " + deviceId + ", deviceType: " + deviceType);
            } catch (IOException e) {
                throw new IotError(Status.DEVICE_TYPE_INVALID, "deviceType decode error: " + e);
            }

            try {
                signature = this.codec.decode(verifyKey, "SV-Msg03", Base64.decode(query.signature()));
            } catch (Exception e) {
                throw new IotError(Status.SIGNATURE_INVALID, "signature decode error");
            }

//            logger.info("deviceSignature: " + Base64.toBase64String(signature));

            if (frameCodecType == XcpFrameCodecType.UNDEFINED) {
                throw new IotError(Status.CODEC_NOT_FOUND, "undefined codec: " + query.codec());
            }

            doVerifyFinish(deviceId, type, signature, frameCodecType).onComplete(ar -> {
                if (ar.succeeded()) {
                    promise.complete(query.result());
                } else {
                    promise.fail(ar.cause());
                }
            });
        } catch (IotError e) {
            promise.fail(e);
        }

        return promise.future();
    }

    private Future<Void> doVerifyFinish(
            String deviceId,
            Urn deviceType,
            byte[] signature,
            XcpFrameCodecType frameCodecType
    ) {
        Promise<Void> promise = Promise.promise();

//        logger.info("doVerifyFinish: " + deviceId + " " + deviceType);

        this.deviceId = deviceId;
        this.summary = new Summary(deviceType, true);
        this.summary.rootId(deviceId);

        if (this.authentication == XcpAuthenticationType.DEVICE_ID) {
            cipher.verify(deviceId, sessionInfo, signature).onComplete(ar -> {
                if (ar.succeeded()) {
                    key = XcpSessionKey.create(frameCodecType, sharedKey);
                    stage = Stage.VERIFY_FINISHED;
                    promise.complete();
                } else {
                    promise.fail(ar.cause());
                }
            });
        } else {
            cipher.verify(deviceType, sessionInfo, signature, deviceId).onComplete(ar -> {
                if (ar.succeeded()) {
                    key = XcpSessionKey.create(frameCodecType, sharedKey);
                    stage = Stage.VERIFY_FINISHED;
                    promise.complete();
                } else {
                    promise.fail(ar.cause());
                }
            });
        }

        return promise.future();
    }

    @Override
    public XcpSessionKey sessionKey() {
        return key;
    }

    @Override
    public String did() {
        return deviceId;
    }

    @Override
    public Summary summary() {
        return summary;
    }

    @Override
    public String version() {
        return version;
    }

    @Override
    public XcpAuthenticationType authenticationType() {
        return authentication;
    }

    private void checkStage(Stage stage) throws IotError {
        if (this.stage != stage) {
            throw new IotError(Status.STATUS_INVALID, "stage invalid");
        }
    }
}