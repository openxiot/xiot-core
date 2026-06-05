package cn.geekcity.xiot.spec.rule;

import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.rule.condition.AbstractCondition;
import cn.geekcity.xiot.spec.rule.condition.ComplexCondition;
import cn.geekcity.xiot.spec.rule.condition.time.CustomDayCondition;
import cn.geekcity.xiot.spec.rule.parser.rdl.operation.OperationParser;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.List;
import java.util.Map;

public class RuleContent {

    private AbstractCondition trigger;
    private AbstractCondition constraint;
    private List<AbstractOperation> operations;

    public RuleContent() {
    }

    public RuleContent(AbstractCondition trigger, List<AbstractOperation> operations) {
        this.trigger = trigger;
        this.operations = operations;
    }

    public RuleContent(AbstractCondition trigger, AbstractCondition constraint, List<AbstractOperation> operations) {
        this.trigger = trigger;
        this.constraint = constraint;
        this.operations = operations;
    }

    public RuleContent(List<AbstractOperation> operations) {
        this.operations = operations;
    }

    public AbstractCondition trigger() {
        return trigger;
    }

    public RuleContent trigger(AbstractCondition trigger) {
        this.trigger = trigger;
        return this;
    }

    public AbstractCondition constraint() {
        return constraint;
    }

    public RuleContent constraint(AbstractCondition condition) {
        this.constraint = condition;
        return this;
    }

    public CustomDayCondition getCustomDayCondition() {
        if (constraint != null) {
            return (CustomDayCondition) constraint.get(CustomDayCondition.class);
        }

        return null;
    }

    public List<AbstractOperation> operations() {
        return operations;
    }

    public RuleContent operations(List<AbstractOperation> operations) {
        this.operations = operations;
        return this;
    }

    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        return checkTrigger(externalValues, propertyValues, event, service) && checkConstraint(externalValues, propertyValues, event, service);
    }

    private boolean checkTrigger(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        return trigger.check(externalValues, propertyValues, event, service);
    }

    private boolean checkConstraint(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        return constraint == null || constraint.check(externalValues, propertyValues, event, service);
    }

//    public List<PropertyID> getPropertyIDs() {
//        return trigger.getPropertyIDs();
//    }
//
//    public List<String> getExternalIDs() {
//        return trigger.getExternalIDs();
//    }

    public boolean containsTrigger(Class<?> clazz) {
        if (trigger != null) {
            return trigger.contains(clazz);
        }

        return false;
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder();

        if (operations != null) {
            if (trigger == null) {
                b.append(OperationParser.toString(operations, false, false));
            } else {
                b.append("IF ");

                addCondition(b, trigger);

                if (constraint != null) {
                    b.append(" AND ");
                    addCondition(b, constraint);
                }

                b.append(" THEN\n");
                b.append(OperationParser.toString(operations));
                b.append("\nENDIF");
            }
        }

        return b.toString();
    }

    private void addCondition(StringBuilder b, AbstractCondition condition) {
        if (condition instanceof ComplexCondition) {
            b.append(condition);
        } else {
            b.append("(");
            b.append(condition);
            b.append(")");
        }
    }
}
