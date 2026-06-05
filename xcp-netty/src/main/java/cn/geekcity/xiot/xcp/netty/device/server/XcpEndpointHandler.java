package cn.geekcity.xiot.xcp.netty.device.server;

import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;

import java.util.List;

/**
 * @author ouyang
 */
public interface XcpEndpointHandler {

    /**
     * handel active
     * @param endpoint endpoint
     */
    void onActive(XcpEndpoint endpoint);

    /**
     * handle inactive
     * @param endpoint endpoint
     */
    void onInactive(XcpEndpoint endpoint);

    /**
     * handle online
     * @param device device
     */
    void online(DeviceImage device);

    /**
     * handle offline
     * @param device device
     */
    void offline(DeviceImage device);

    /**
     * handle children added
     * @param bridge root
     * @param children children
     */
    void onChildrenAdded(DeviceImage bridge, List<DeviceImage> children);

    /**
     * handle children removed
     * @param bridge root
     * @param children children
     */
    void onChildrenRemoved(DeviceImage bridge, List<DeviceImage> children);

    /**
     * handle properties changed
     * @param device device
     * @param properties properties
     */
    void onPropertiesChanged(DeviceImage device, List<PropertyOperation> properties);

    /**
     * handle event occurred
     * @param device device
     * @param event event
     */
    void onEventOccurred(DeviceImage device, EventOperation event);
}