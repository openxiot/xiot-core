package cn.geekcity.xiot.spec.operation;

/**
 * @author ouyang
 */
public class SleepOperation extends AbstractOperation {

    private int seconds;

    public SleepOperation() {
    }

    public SleepOperation(int seconds) {
        this.seconds = seconds;
    }

    public SleepOperation(SleepOperation other) {
        this.seconds = other.seconds;
    }

    public int seconds() {
        return seconds;
    }

    public SleepOperation seconds(int value) {
        this.seconds = value;
        return this;
    }

    @Override
    public String toString() {
        return toString(true, false);
    }

    @Override
    public String toString(boolean pretty, boolean tab) {
        StringBuilder b = new StringBuilder();

        if (tab) {
            b.append("    ");
        }

        b.append("SLEEP");
        b.append(" => ");
        b.append(seconds);
        b.append(";");

        return b.toString();
    }
}