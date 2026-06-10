package cn.geekcity.xiot.spec.by;

public class Updater {

    private String id;
    private String name;
    private int timestamp;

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

    public int timestamp() {
        return timestamp;
    }

    public Updater timestamp(int timestamp) {
        this.timestamp = timestamp;
        return this;
    }
}
