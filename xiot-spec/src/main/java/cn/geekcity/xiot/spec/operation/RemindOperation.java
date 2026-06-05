package cn.geekcity.xiot.spec.operation;

/**
 * @author ouyang
 */
public class RemindOperation extends AbstractOperation {

    private String text;

    public RemindOperation() {
    }

    public RemindOperation(RemindOperation other) {
        this.text = other.text;
    }

    public String text() {
        return text;
    }

    public RemindOperation text(String text) {
        this.text = text;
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

        b.append("REMIND");
        b.append(" => ");
        b.append("\"").append(text).append("\"");
        b.append(";");

        return b.toString();
    }
}