package cn.geekcity.xiot.spec.history;

import java.util.List;

/**
 * 一台设备的历史数据（属性 + 事件）。模仿 {@link cn.geekcity.xiot.spec.shadow.DeviceShadow}
 * 的封装形态：持有 did 与两张记录表，fluent 访问。
 *
 * @author ouyang
 */
public class DeviceHistory {

    private String did;
    private List<PropertyHistory> properties;
    private List<EventHistory> events;

    public DeviceHistory(String did, List<PropertyHistory> properties, List<EventHistory> events) {
        this.did = did;
        this.properties = properties;
        this.events = events;
    }

    public String did() {
        return did;
    }

    public DeviceHistory did(String did) {
        this.did = did;
        return this;
    }

    public List<PropertyHistory> properties() {
        return properties;
    }

    public DeviceHistory properties(List<PropertyHistory> properties) {
        this.properties = properties;
        return this;
    }

    public List<EventHistory> events() {
        return events;
    }

    public DeviceHistory events(List<EventHistory> events) {
        this.events = events;
        return this;
    }
}
