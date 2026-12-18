package cn.geekcity.xiot.spec.history;

/**
 * 一条属性变更记录。字段与 service-event 落库的 PropertyChangedHistory 同形。
 *
 * @author ouyang
 */
public class PropertyChangedHistory {

    /** 记录时间（epoch 毫秒） */
    private Long timestamp;
    /** 属性标识，形如 {@code did.siid.piid} */
    private String pid;
    private Object value;

    public PropertyChangedHistory(Long timestamp, String pid, Object value) {
        this.timestamp = timestamp;
        this.pid = pid;
        this.value = value;
    }

    public Long timestamp() {
        return timestamp;
    }

    public PropertyChangedHistory timestamp(Long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public String pid() {
        return pid;
    }

    public PropertyChangedHistory pid(String pid) {
        this.pid = pid;
        return this;
    }

    public Object value() {
        return value;
    }

    public PropertyChangedHistory value(Object value) {
        this.value = value;
        return this;
    }
}
