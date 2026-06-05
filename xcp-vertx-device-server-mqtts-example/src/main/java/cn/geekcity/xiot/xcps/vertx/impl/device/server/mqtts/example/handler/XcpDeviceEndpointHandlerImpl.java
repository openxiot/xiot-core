package cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example.handler;

import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceEndpoint;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceEndpointHandler;
import io.vertx.core.Future;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.List;

public class XcpDeviceEndpointHandlerImpl implements XcpDeviceEndpointHandler {

    private static final String TAG = XcpDeviceEndpointHandlerImpl.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);

    @Override
    public Future<Void> onActive(XcpDeviceEndpoint endpoint) {
        logger.info("onActive");
        new QueryThread(endpoint);
        return Future.succeededFuture();
    }

    @Override
    public void onInactive(XcpDeviceEndpoint endpoint) {
        logger.info("onInactive");
    }

    @Override
    public void online(XcpDeviceEndpoint endpoint, DeviceImage device, String stanzaId) {
        logger.info("online");
    }

    @Override
    public void offline(XcpDeviceEndpoint endpoint, DeviceImage device, String stanzaId) {
        logger.info("offline");
    }

    @Override
    public Future<Void> onChildrenActive(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId) {
        return Future.succeededFuture();
    }

    @Override
    public Future<Void> onChildrenInactive(XcpDeviceEndpoint endpoint, DeviceImage root, String stanzaId) {
        return Future.succeededFuture();
    }

    @Override
    public void onChildrenAdded(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId) {

    }

    @Override
    public void onChildrenRemoved(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId) {

    }

    @Override
    public void onPropertiesChanged(XcpDeviceEndpoint endpoint, List<PropertyOperation> properties, String stanzaId) {

    }

    @Override
    public void onEventOccurred(XcpDeviceEndpoint endpoint, EventOperation event, String stanzaId) {

    }

    @Override
    public void onSummaryChanged(XcpDeviceEndpoint endpoint, String did, Summary summary, String stanzaId) {

    }

    @Override
    public void onAccessKeyChanged(XcpDeviceEndpoint endpoint, String did, String accessKey, String stanzaId) {

    }
}
