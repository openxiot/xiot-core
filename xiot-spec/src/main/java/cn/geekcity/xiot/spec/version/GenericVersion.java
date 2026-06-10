package cn.geekcity.xiot.spec.version;

// 通用版本，name是版本名称，用来显示，code是版本代码，用来做比较。
public class GenericVersion implements Comparable<GenericVersion> {

    private String name;
    private int code;

    public String name() {
        return name;
    }

    public GenericVersion name(String name) {
        this.name = name;
        return this;
    }

    public int code() {
        return code;
    }

    public GenericVersion code(int code) {
        this.code = code;
        return this;
    }

    @Override
    public int compareTo(GenericVersion o) {
        return this.code - o.code;
    }
}
