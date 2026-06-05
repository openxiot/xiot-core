package cn.geekcity.xiot.spec.instance;

public class Element {

    private int iid;
    private int minSize;
    private int maxSize;

    public Element(Element other) {
        this.iid = other.iid;
        this.minSize = other.minSize;
        this.maxSize = other.maxSize;
    }

    public Element(int iid) {
        this(iid,8, 255);
    }

    public Element(int iid, int min, int max) {
        this.iid = iid;
        this.minSize = min;
        this.maxSize = max;
    }

    public int iid() {
        return iid;
    }

    public void iid(int iid) {
        this.iid = iid;
    }

    public int minSize() {
        return minSize;
    }

    public void minSize(int min) {
        this.minSize = min;
    }

    public int maxSize() {
        return maxSize;
    }

    public void maxSize(int max) {
        this.maxSize = max;
    }
}