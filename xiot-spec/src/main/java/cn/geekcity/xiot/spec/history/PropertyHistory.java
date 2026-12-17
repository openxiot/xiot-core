package cn.geekcity.xiot.spec.history;

/**
 * 一条属性历史记录。字段与 service-event 落库的 PropertyHistory 同形。
 *
 * @author ouyang
 */
public class PropertyHistory {

    /** 记录时间（epoch 毫秒） */
    private Long timestamp;
    /** 属性标识，形如 {@code did.siid.piid} */
    private String pid;
    private Object value;

    public PropertyHistory(Long timestamp, String pid, Object value) {
        this.timestamp = timestamp;
        this.pid = pid;
        this.value = value;
    }

    public Long timestamp() {
        return timestamp;
    }

    public PropertyHistory timestamp(Long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public String pid() {
        return pid;
    }

    public PropertyHistory pid(String pid) {
        this.pid = pid;
        return this;
    }

    public Object value() {
        return value;
    }

    public PropertyHistory value(Object value) {
        this.value = value;
        return this;
    }
}
