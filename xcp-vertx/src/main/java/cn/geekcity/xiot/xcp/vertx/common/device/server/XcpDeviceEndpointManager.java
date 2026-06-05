package cn.geekcity.xiot.xcp.vertx.common.device.server;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.device.control.*;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.common.device.server.impl.XcpDeviceEndpointManagerImpl;
import io.vertx.core.Future;

import java.util.Collection;
import java.util.List;

public interface XcpDeviceEndpointManager extends XcpDeviceEndpointHandler {

    static XcpDeviceEndpointManager create() {
        return new XcpDeviceEndpointManagerImpl();
    }

    void handler(XcpDeviceEndpointHandler handler);

    void close();

    Collection<XcpDeviceEndpoint> getEndpoints();

    List<Shadow> getShadow(String did);

    void send(String did, Message<? extends Notice> message);

    Future<IQ> getProperties(GetProperties.Query query);

    Future<IQ> setProperties(SetProperties.Query query);

    Future<IQ> invokeActions(InvokeActions.Query query);

    Future<IQ> getProperty(GetProperty.Query query);

    Future<IQ> setProperty(SetProperty.Query query);

    Future<IQ> invokeAction(InvokeAction.Query query);
}
