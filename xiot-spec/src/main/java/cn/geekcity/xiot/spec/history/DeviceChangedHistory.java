package cn.geekcity.xiot.spec.history;

import java.util.List;

/**
 * 一台设备的变更历史（属性 + 事件 + 摘要）。模仿 {@link cn.geekcity.xiot.spec.shadow.DeviceShadow}
 * 的封装形态：持有 did 与三张记录表，fluent 访问。
 *
 * @author ouyang
 */
public class DeviceChangedHistory {

    private String did;
    private List<PropertyChangedHistory> properties;
    private List<EventOccurredHistory> events;
    private List<SummaryChangedHistory> summaries;

    public DeviceChangedHistory(String did, List<PropertyChangedHistory> properties, List<EventOccurredHistory> events) {
        this.did = did;
        this.properties = properties;
        this.events = events;
    }

    public String did() {
        return did;
    }

    public DeviceChangedHistory did(String did) {
        this.did = did;
        return this;
    }

    public List<PropertyChangedHistory> properties() {
        return properties;
    }

    public DeviceChangedHistory properties(List<PropertyChangedHistory> properties) {
        this.properties = properties;
        return this;
    }

    public List<EventOccurredHistory> events() {
        return events;
    }

    public DeviceChangedHistory events(List<EventOccurredHistory> events) {
        this.events = events;
        return this;
    }

    public List<SummaryChangedHistory> summaries() {
        return summaries;
    }

    public DeviceChangedHistory summaries(List<SummaryChangedHistory> summaries) {
        this.summaries = summaries;
        return this;
    }
}
