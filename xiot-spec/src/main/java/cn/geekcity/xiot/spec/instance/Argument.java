package cn.geekcity.xiot.spec.instance;

public class Argument {

    private int piid;
    private int minRepeat;
    private int maxRepeat;

    public Argument(Argument other) {
        this.piid = other.piid;
        this.minRepeat = other.minRepeat;
        this.maxRepeat = other.maxRepeat;
    }

    public Argument(int piid) {
        this(piid,1, 1);
    }

    public Argument(int piid, int min, int max) {
        this.piid = piid;
        this.minRepeat = min;
        this.maxRepeat = max;
    }

    public int piid() {
        return piid;
    }

    public void piid(int piid) {
        this.piid = piid;
    }

    public int minRepeat() {
        return minRepeat;
    }

    public void minRepeat(int min) {
        this.minRepeat = min;
    }

    public int maxRepeat() {
        return maxRepeat;
    }

    public void maxRepeat(int max) {
        this.maxRepeat = max;
    }
}