package cn.geekcity.xiot.spec.by;

public class Creator {

    private String id;
    private String name;
    private long timestamp;

    public String id() {
        return id;
    }

    public Creator id(String id) {
        this.id = id;
        return this;
    }

    public String name() {
        return name;
    }

    public Creator name(String name) {
        this.name = name;
        return this;
    }

    public long timestamp() {
        return timestamp;
    }

    public Creator timestamp(long timestamp) {
        this.timestamp = timestamp;
        return this;
    }
}
