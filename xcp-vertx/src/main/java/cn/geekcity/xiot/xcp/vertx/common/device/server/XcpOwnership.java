package cn.geekcity.xiot.xcp.vertx.common.device.server;

import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import io.vertx.core.Future;

import java.util.List;

public interface XcpOwnership {

    /**
     * 添加设备所有者。
     *
     * 通过此方法可以将一个新的设备所有者添加到系统中，此操作是异步的，调用者不会立即得到结果，
     * 而是通过Future<Void>来获取操作是否成功。这种方法的设计允许系统在处理添加操作时，
     * 不阻塞调用线程，从而提高系统的响应能力和吞吐量。
     *
     * @param did 设备标识符，用于指定要添加所有者的设备。
     * @param owner 设备所有者的详细信息，包括身份标识、权限等。
     * @return 一个Future对象，用于异步获取操作结果。注意，此方法返回的Future<Void>意味着操作的结果
     *         仅表示操作是否成功，不返回具体的成功信息。
     */
    Future<Void> addOwner(String did, DeviceOwner owner);

    /**
     * 从设备拥有者列表中移除一个拥有者。
     *
     * 本函数通过异步方式执行，返回一个Future对象，用于查询操作结果。此操作的目的是从指定设备（由did标识）的拥有者列表中移除一个指定的拥有者（由owner标识）。
     *
     * @param did 设备标识符，用于指定需要操作的设备。
     * @param owner 拥有者标识符，用于指定需要移除的拥有者。
     * @return 返回一个Future<Void>对象，表示异步操作的结果。由于操作没有返回值，因此Future的泛型参数为Void。
     */
    Future<Void> removeOwner(String did, DeviceOwner owner);

    /**
     * 通过设备ID异步获取设备所有者的列表。
     *
     * 本方法使用Future模式返回一个列表，该列表包含指定设备的所有者字符串。这种方法的设计允许调用者在结果实际可用之前进行其他操作，
     * 并且可以在结果准备就绪时通过Future对象检索结果。这种方式特别适用于需要进行长时间运行的操作，例如数据库查询或网络请求，
     * 而不想阻塞当前线程或执行环境。
     *
     * @param did 设备的唯一标识符。这个参数用于查询特定设备的所有者信息。
     * @return 一个Future对象，该对象包含一个字符串列表，列表中的每个字符串代表一个设备所有者。如果查询尚未完成，Future对象将不会返回结果。
     */
    Future<List<DeviceOwner>> getOwners(String did);

}
