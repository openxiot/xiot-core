package cn.geekcity.xiot.xcp.vertx.common.device.server;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.summary.Summary;
import io.vertx.core.Future;

import java.util.List;

public interface XcpDeviceFactory {

    /**
     * 根据设备ID和摘要信息创建新的DeviceImage实例。
     *
     * @param did 设备ID
     * @param summary 摘要信息
     * @return 返回一个表示新创建的DeviceImage实例的Future对象
     */
    Future<DeviceImage> newInstance(String did, Summary summary);

    /**
     * 创建一个新的设备实例列表。
     *
     * @param children 设备子列表
     * @return 返回一个包含新设备实例的列表
     */
    Future<List<DeviceImage>> newInstances(List<Device> children);
}