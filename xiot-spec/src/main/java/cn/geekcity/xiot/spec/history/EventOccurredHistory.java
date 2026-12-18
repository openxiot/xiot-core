package cn.geekcity.xiot.spec.history;

import java.util.List;
import java.util.Map;

/**
 * 一条事件历史记录。字段与 service-event 落库的 EventOccurredHistory 同形。
 *
 * @author ouyang
 */
public class EventOccurredHistory {

    /** 记录时间（epoch 毫秒） */
    private Long timestamp;
    /** 事件标识，形如 {@code did.siid.eiid} */
    private String eid;
    /** 输出标识（有输出参数时） */
    private String oid;
    /** 入参：参数序号 → 取值列表 */
    private Map<Integer, List<Object>> arguments;

    public EventOccurredHistory(Long timestamp, String eid, String oid, Map<Integer, List<Object>> arguments) {
        this.timestamp = timestamp;
        this.eid = eid;
        this.oid = oid;
        this.arguments = arguments;
    }

    public Long timestamp() {
        return timestamp;
    }

    public EventOccurredHistory timestamp(Long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public String eid() {
        return eid;
    }

    public EventOccurredHistory eid(String eid) {
        this.eid = eid;
        return this;
    }

    public String oid() {
        return oid;
    }

    public EventOccurredHistory oid(String oid) {
        this.oid = oid;
        return this;
    }

    public Map<Integer, List<Object>> arguments() {
        return arguments;
    }

    public EventOccurredHistory arguments(Map<Integer, List<Object>> arguments) {
        this.arguments = arguments;
        return this;
    }
}
