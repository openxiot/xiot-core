package cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import java.util.Collection;
import java.util.List;

public interface XcpControllerHandler {

    /**
     * 监控监测
     * @return 随机数据
     */
    Future<JsonObject> getHealth();

    /**
     * 读取根设备
     * @return 根设备
     */
    Future<Device> getRoot();

    /**
     * 读取设备列表
     * @return 设备列表
     */
    Future<Collection<Device>> getDevices();

    /**
     * 读取指定设备
     * @param did 设备ID
     * @return 设备
     */
    Future<Device> getDevice(String did);

    /**
     * 异步获取产品实例定义
     *
     * @param type device type
     * @return 返回一个Future对象，该对象包含一个JsonObject，其中包含实例的详细信息。
     */
    Future<JsonObject> getInstance(String type);

    /**
     * 读取设备影子
     * @param did 设备ID
     * @return 设备影子
     */
    Future<DeviceShadow> getShadow(String did);

    /**
     * 读取多个设备影子
     * @param deviceIds 设备ID列表
     * @return 设备影子
     */
    Future<List<DeviceShadow>> getShadows(List<String> deviceIds);

    /**
     * 读属性
     * @param property 待读的属性
     * @return 属性
     */
    Future<PropertyOperation> getProperty(PropertyOperation property);

    /**
     * 写属性
     * @param property 待写的属性
     * @return 属性
     */
    Future<PropertyOperation> setProperty(PropertyOperation property);

    /**
     * 执行方法
     * @param action 待执行的方法
     * @return 属性
     */
    Future<ActionOperation> invokeAction(ActionOperation action);

    /**
     * 读多个属性
     * @param properties 待读的属性列表
     * @return 属性
     */
    Future<Collection<PropertyOperation>> getProperties(List<PropertyOperation> properties);

    /**
     * 写多个属性
     * @param properties 待写的属性列表
     * @return 属性
     */
    Future<Collection<PropertyOperation>> setProperties(List<PropertyOperation> properties);

    /**
     * 执行多个方法
     * @param actions 待执行的方法列表
     * @return 属性
     */
    Future<Collection<ActionOperation>> invokeActions(List<ActionOperation> actions);
}
