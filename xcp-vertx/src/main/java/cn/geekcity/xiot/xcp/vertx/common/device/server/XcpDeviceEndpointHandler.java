package cn.geekcity.xiot.xcp.vertx.common.device.server;

import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.summary.Summary;
import io.vertx.core.Future;

import java.util.List;

/**
 * ---------------------
 * 根节点
 * 1. getProperties
 * 2. onActive (save properties to shadow)
 * 3. online
 * ---------------------
 * 子设备
 * 1. getProperties
 * 2. onChildrenActive (save properties to shadow)
 * 3. online/offline
 */
public interface XcpDeviceEndpointHandler {

    Future<Void> onActive(XcpDeviceEndpoint endpoint);

    void onInactive(XcpDeviceEndpoint endpoint);

    Future<Void> onChildrenActive(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId);

    Future<Void> onChildrenInactive(XcpDeviceEndpoint endpoint, DeviceImage root, String stanzaId);

    void online(XcpDeviceEndpoint endpoint, DeviceImage device, String stanzaId);

    void offline(XcpDeviceEndpoint endpoint, DeviceImage device, String stanzaId);

    void onChildrenAdded(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId);

    void onChildrenRemoved(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId);

    void onPropertiesChanged(XcpDeviceEndpoint endpoint, List<PropertyOperation> properties, String stanzaId);

    void onEventOccurred(XcpDeviceEndpoint endpoint, EventOperation event, String stanzaId);

    void onSummaryChanged(XcpDeviceEndpoint endpoint, String did, Summary summary, String stanzaId);

    void onAccessKeyChanged(XcpDeviceEndpoint endpoint, String did, String accessKey, String stanzaId);
}