package cn.geekcity.xiot.xcp.vertx.keypair.device.server;

import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.common.authentication.XcpAuthenticationType;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;
import cn.geekcity.xiot.xcp.vertx.keypair.common.authentication.XcpSessionKey;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl.XcpDeviceEndpointVerifierImpl;
import io.vertx.core.Future;

public interface XcpDeviceEndpointVerifier {

    static XcpDeviceEndpointVerifier create(XcpDeviceServerCipher cipher) {
        return new XcpDeviceEndpointVerifierImpl(cipher);
    }

    Initialize.Result handle(Initialize.Query query) throws IotError;

    VerifyStart.Result handle(VerifyStart.Query query) throws IotError;

    Future<VerifyFinish.Result> handle(VerifyFinish.Query query);

    XcpSessionKey sessionKey();

    String did();

    Summary summary();

    String version();

    XcpAuthenticationType authenticationType();
}