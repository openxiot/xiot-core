package cn.geekcity.xiot.spec.operation;

/**
 * @author ouyang
 *
 */
public class RuleOperation extends AbstractOperation {

    private String ruleId;

    public RuleOperation() {
    }

    public RuleOperation(String ruleId) {
        this.ruleId = ruleId;
    }

    public RuleOperation(RuleOperation other) {
        this.ruleId = other.ruleId;
    }

    public String ruleId() {
        return ruleId;
    }

    public RuleOperation ruleId(String sceneId) {
        this.ruleId = sceneId;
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

        b.append("@");
        b.append(ruleId);
        b.append(";");

        return b.toString();
    }
}