package cn.geekcity.xiot.spec.rule.parser.rdl.condition.parser2;

import cn.geekcity.xiot.spec.rule.condition.AbstractCondition;
import cn.geekcity.xiot.spec.rule.condition.EventCondition;
import cn.geekcity.xiot.spec.rule.condition.ExternalCondition;
import cn.geekcity.xiot.spec.rule.condition.PropertyCondition;

public class Token2 {

    public enum Type {
        PROPERTY_CONDITION,
        EXTERNAL_CONDITION,
        EVENT_CONDITION,
        COMPARISON_OPERATOR,
        LOGICAL_OPERATOR,
    }

    private Type type;
    private AbstractCondition condition;
    private String operator;

    public Token2(AbstractCondition condition) {
        if (condition instanceof PropertyCondition) {
            this.type = Type.PROPERTY_CONDITION;
        } else if (condition instanceof EventCondition) {
            this.type = Type.EVENT_CONDITION;
        } else if (condition instanceof ExternalCondition) {
            this.type = Type.EXTERNAL_CONDITION;
        }

        this.condition = condition;
    }

    public Token2(Type type, String operator) {
        this.type = type;
        this.operator = operator;
    }

    public Type type() {
        return type;
    }

    public Token2 type(Type type) {
        this.type = type;
        return this;
    }

    public AbstractCondition condition() {
        return condition;
    }

    public Token2 condition(AbstractCondition condition) {
        this.condition = condition;
        return this;
    }

    public String operator() {
        return operator;
    }

    public Token2 operator(String operator) {
        this.operator = operator;
        return this;
    }

    @Override
    public String toString() {
        switch (type) {
            case PROPERTY_CONDITION:
            case EVENT_CONDITION:
                return condition.toString();

            case EXTERNAL_CONDITION:
                return '@' + condition.toString();

            case COMPARISON_OPERATOR:
            case LOGICAL_OPERATOR:
                return operator;

            default:
                return "?";
        }
    }
}
