package cn.geekcity.xiot.xcp.netty.device.server;

import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.common.authentication.XcpAuthenticationType;
import cn.geekcity.xiot.xcp.common.authentication.XcpSessionKey;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.Initialize;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyFinish;
import cn.geekcity.xiot.xcp.stanza.iq.device.verify.keypair.VerifyStart;

/**
 * XcpEndpointVerifier
 */
public interface XcpEndpointVerifier {

    /**
     * handle query for initialize
     * @param query query
     * @return result
     * @throws IotError error
     */
    Initialize.Result handle(Initialize.Query query) throws IotError;

    /**
     * handle query for verify start
     * @param query query
     * @return result
     * @throws IotError error
     */
    VerifyStart.Result handle(VerifyStart.Query query) throws IotError;

    /**
     * handle query for verify finish
     * @param query query
     * @return result
     * @throws IotError error
     */
    VerifyFinish.Result handle(VerifyFinish.Query query) throws IotError;

    /**
     * get session key
     * @return key
     */
    XcpSessionKey getSessionKey();

    /**
     * get device id
     * @return device id
     */
    String getDeviceId();

    /**
     * get summary
     * @return summary
     */
    Summary getSummary();

    /**
     * get version
     * @return version
     */
    String getVersion();

    /**
     * get authentication type
     * @return type
     */
    XcpAuthenticationType getAuthenticationType();
}