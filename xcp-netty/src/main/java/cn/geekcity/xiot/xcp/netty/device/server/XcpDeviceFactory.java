package cn.geekcity.xiot.xcp.netty.device.server;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;

import java.util.List;

/**
 * @author ouyang
 */
public interface XcpDeviceFactory {

    /**
     * create instance for device
     * @param did did
     * @param summary summary
     * @param handler async handler
     */
    void newInstance(String did, Summary summary, XcpCompletedHandler<DeviceImage> handler);

    /**
     * create instance for device
     * @param root root id
     * @param children children
     * @param handler async handler
     */
    void newInstances(String root, List<Device> children, XcpCompletedHandler<List<DeviceImage>> handler);
}
