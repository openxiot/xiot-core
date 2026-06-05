package cn.geekcity.xiot.spec.rule.condition;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.rule.condition.operator.LogicalOperator;
import cn.geekcity.xiot.spec.rule.condition.operator.logical.Logic;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ComplexCondition extends AbstractCondition {

    private LogicalOperator operator;
    private List<AbstractCondition> conditions = new ArrayList<>();

    public ComplexCondition(LogicalOperator operator) {
        this.operator = operator;
    }

    public ComplexCondition(LogicalOperator operator, List<AbstractCondition> conditions) {
        this.operator = operator;
        this.conditions = conditions;
    }

    public ComplexCondition(LogicalOperator operator, AbstractCondition ...conditions) {
        this.operator = operator;
        this.conditions = Arrays.asList(conditions);
    }

    public List<AbstractCondition> conditions() {
        return conditions;
    }

    public ComplexCondition conditions(List<AbstractCondition> conditions) {
        this.conditions = conditions;
        return this;
    }

    public LogicalOperator operator() {
        return operator;
    }

    public ComplexCondition operator(LogicalOperator operator) {
        this.operator = operator;
        return this;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("(");

        for (int i = conditions.size() - 1; i >= 0; i--) {
            AbstractCondition condition = conditions.get(i);

            sb.append(condition.toString());

            if (i != 0) {
                sb.append(" ");
                sb.append(operator.toString());
                sb.append(" ");
            }
        }

        sb.append(")");

        return sb.toString();
    }

    @Override
    public boolean contains(Class<?> clazz) {
        for (AbstractCondition condition : conditions) {
            if (condition.contains(clazz)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public AbstractCondition get(Class<?> clazz) {
        for (AbstractCondition condition : conditions) {
            AbstractCondition c = condition.get(clazz);
            if (c != null) {
                return c;
            }
        }

        return null;
    }

    @Override
    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        List<Boolean> result = new ArrayList<>();

        for (AbstractCondition condition : conditions) {
            result.add(condition.check(externalValues, propertyValues, event, service));
        }

        return Logic.check(operator, result);

//        boolean ret = Logic.check(operator, result);
//        System.out.println(toString() + " ===> " + ret);
//        return ret;
    }

    @Override
    public List<PropertyID> getPropertyIDs() {
        List<PropertyID> list = new ArrayList<>();

        for (AbstractCondition condition : conditions) {
            list.addAll(condition.getPropertyIDs());
        }

        return list;
    }

    @Override
    public List<String> getExternalIDs() {
        List<String> list = new ArrayList<>();

        for (AbstractCondition condition : conditions) {
            list.addAll(condition.getExternalIDs());
        }

        return list;
    }
}
