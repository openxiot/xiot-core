package cn.geekcity.xiot.spec.by;

public class Creator {

    private String id;
    private String name;
    private int timestamp;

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

    public int timestamp() {
        return timestamp;
    }

    public Creator timestamp(int timestamp) {
        this.timestamp = timestamp;
        return this;
    }
}
