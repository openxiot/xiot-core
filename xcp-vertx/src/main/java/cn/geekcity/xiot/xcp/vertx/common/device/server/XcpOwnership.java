package cn.geekcity.xiot.xcp.vertx.common.device.server;

import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import io.vertx.core.Future;

import java.util.List;

public interface XcpOwnership {

    /**
     * 添加设备所有者。
     *
     * @param did 设备标识符，用于指定要添加所有者的设备。
     * @param owner 设备所有者的详细信息，包括身份标识、权限等。
     * @return 一个Future对象，用于异步获取操作结果。
     */
    Future<Void> addOwner(String did, DeviceOwner owner);

    /**
     * 从设备拥有者列表中移除一个拥有者。
     *
     * @param did 设备标识符，用于指定需要操作的设备。
     * @param owner 拥有者标识符，用于指定需要移除的拥有者。
     * @return 一个Future对象，用于异步获取操作结果。
     */
    Future<Void> removeOwner(String did, DeviceOwner owner);

    /**
     * 通过设备ID异步获取设备所有者的列表。
     *
     * @param did 设备的唯一标识符。这个参数用于查询特定设备的所有者信息。
     * @return 设备所有者的列表。
     */
    Future<List<DeviceOwner>> getOwners(String did);

}
