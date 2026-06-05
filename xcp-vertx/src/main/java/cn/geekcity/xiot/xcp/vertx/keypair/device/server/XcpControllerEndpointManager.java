package cn.geekcity.xiot.xcp.vertx.keypair.device.server;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl.XcpControllerEndpointManagerImpl;
import io.vertx.core.Future;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.impl.logging.Logger;

import java.util.Collection;
import java.util.function.Function;

/**
 * @author ouyang
 */
public interface XcpControllerEndpointManager extends XcpControllerEndpointHandler {

    static XcpControllerEndpointManager create(
            XcpControllerType type,
            StanzaCodec codec,
            Function<IQQuery, Future<IQ>> executor
    ) {
        return new XcpControllerEndpointManagerImpl(type, codec, executor);
    }

    Collection<XcpControllerEndpoint> getEndpoints();

    void handler(XcpControllerEndpointHandler handler);

    void handleRequest(HttpServerRequest request);
}
