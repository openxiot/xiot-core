package cn.geekcity.xiot.xcp.netty.device.server.impl;

import cn.geekcity.xiot.crypto.bytes.Bytes;
import cn.geekcity.xiot.crypto.codec.DataCodec;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Keypair;
import cn.geekcity.xiot.crypto.curve25519.Curve25519Util;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyCreator;
import cn.geekcity.xiot.crypto.hkdf.xcp.XcpKeyType;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.common.authentication.CodecFactory;
import cn.geekcity.xiot.xcp.common.authentication.XcpAuthenticationType;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.common.authentication.XcpSessionKey;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import cn.geekcity.xiot.xcp.netty.device.server.XcpEndpointVerifier;
import cn.geekcity.xiot.xcp.netty.device.server.XcpServerCipher;
import org.bouncycastle.util.encoders.Base64;

import java.io.IOException;

/**
 * @author ouyang
 */
public class XcpEndpointVerifierImpl implements XcpEndpointVerifier {
    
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
    private final XcpServerCipher cipher;
    private byte[] sharedKey;
    private byte[] verifyKey;
    private byte[] sessionInfo;
    private XcpSessionKey key;
    private String did;
    private Summary summary;
    private final DataCodec codec;

    /**
     * construct verifier for endpoint
     * @param cipher server cipher
     */
    public XcpEndpointVerifierImpl(XcpServerCipher cipher) {
        this.cipher = cipher;
        this.key = new XcpSessionKey(XcpFrameCodecType.NOT_CRYPT, null, null);
        this.codec = CodecFactory.create(XcpFrameCodecType.CHACHA20_POLY1305);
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
        System.out.println("authen: " + query.authentication());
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
        System.out.println("SharedKey: " + Base64.toBase64String(sharedKey));

        // VerifyKey
        verifyKey = XcpKeyCreator.create(sharedKey, XcpKeyType.SESSION_VERIFY_ENCRYPT_KEY);
        System.out.println("VerifyKey: " + Base64.toBase64String(verifyKey));

        // SessionInfo =  (A | B);
        sessionInfo = Bytes.join(devicePublicKey, keyPair.getPublicKey());
        System.out.println("sessionInfo: " + Base64.toBase64String(sessionInfo));

        byte[] signature = cipher.sign(sessionInfo);
        System.out.println("serverSignature: " + Base64.toBase64String(signature));

        // signature
        byte[] encryptedSignature;

        try {
            encryptedSignature = this.codec.encode(verifyKey, "SV-Msg02", signature);
        } catch (IOException e) {
            throw new IotError(Status.INTERNAL_ERROR, "internal error");
        }

        System.out.println("encryptedServerSignature.length: " + encryptedSignature.length);
        System.out.println("encryptedServerSignature: " + Base64.toBase64String(encryptedSignature));

        stage = Stage.VERIFY_STARTED;
        return query.result(Base64.toBase64String(keyPair.getPublicKey()), Base64.toBase64String(encryptedSignature));
    }

    @Override
    public VerifyFinish.Result handle(VerifyFinish.Query query) throws IotError {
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
        String deviceType;
        XcpFrameCodecType codec = XcpFrameCodecType.from(query.codec());

        try {
            deviceId = new String(this.codec.decode(verifyKey, "SV-Msg03", Base64.decode(query.deviceId())));
            deviceType = new String(this.codec.decode(verifyKey, "SV-Msg03", Base64.decode(query.deviceType())));
        } catch (IOException e) {
            throw new IotError(Status.DEVICE_ID_INVALID, "udid decode error");
        }

        try {
            signature = this.codec.decode(verifyKey, "SV-Msg03", Base64.decode(query.signature()));
        } catch (Exception e) {
            throw new IotError(Status.SIGNATURE_INVALID, "device summary decode error");
        }

        System.out.println("deviceSignature: " + Base64.toBase64String(signature));

        if (codec == XcpFrameCodecType.UNDEFINED) {
            throw new IotError(Status.CODEC_NOT_FOUND, "undefined codec: " +  query.codec());
        }

        if (! doVerifyFinish(deviceId, deviceType, signature, codec)) {
            throw new IotError(Status.CODEC_NOT_FOUND, "verify finished error!");
        }

        return query.result();
    }

    private boolean doVerifyFinish(String deviceId,
                                   String deviceType,
                                   byte[] signature,
                                   XcpFrameCodecType codec) {
        System.out.println("doVerifyFinish deviceId: " + deviceId);

        this.did = deviceId;
        this.summary = new Summary(deviceType, true);

        if (this.authentication == XcpAuthenticationType.DEVICE_ID) {
            if (cipher.verify(deviceId, sessionInfo, signature)) {
                key = new XcpSessionKey(codec,
                        XcpKeyCreator.create(sharedKey, XcpKeyType.DEVICE_TO_SERVER_KEY),
                        XcpKeyCreator.create(sharedKey, XcpKeyType.SERVER_TO_DEVICE_KEY)
                );

                stage = Stage.VERIFY_FINISHED;
                return true;
            } else {
                return false;
            }
        } else {
            if (cipher.verify(new DeviceType(deviceType), sessionInfo, signature)) {
                key = new XcpSessionKey(codec,
                        XcpKeyCreator.create(sharedKey, XcpKeyType.DEVICE_TO_SERVER_KEY),
                        XcpKeyCreator.create(sharedKey, XcpKeyType.SERVER_TO_DEVICE_KEY)
                );

                stage = Stage.VERIFY_FINISHED;
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public XcpSessionKey getSessionKey()  {
        return key;
    }

    @Override
    public String getDeviceId() {
        return did;
    }

    @Override
    public Summary getSummary() {
        return summary;
    }

    @Override
    public String getVersion() {
        return version;
    }

    @Override
    public XcpAuthenticationType getAuthenticationType() {
        return authentication;
    }

    private void checkStage(Stage stage) throws IotError {
        if (this.stage != stage) {
            throw new IotError(Status.STATUS_INVALID, "stage invalid");
        }
    }
}