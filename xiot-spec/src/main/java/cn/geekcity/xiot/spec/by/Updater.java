package cn.geekcity.xiot.spec.by;

public class Updater {

    private String id;
    private String name;
    private long timestamp;

    public String id() {
        return id;
    }

    public Updater id(String id) {
        this.id = id;
        return this;
    }

    public String name() {
        return name;
    }

    public Updater name(String name) {
        this.name = name;
        return this;
    }

    public long timestamp() {
        return timestamp;
    }

    public Updater timestamp(long timestamp) {
        this.timestamp = timestamp;
        return this;
    }
}
