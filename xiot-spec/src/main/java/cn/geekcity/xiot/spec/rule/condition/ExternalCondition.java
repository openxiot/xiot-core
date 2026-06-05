package cn.geekcity.xiot.spec.rule.condition;

import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExternalCondition extends AbstractCondition {

    private String id;
    private ComparisonOperator operator;
    private Object value;

    public ExternalCondition() {
    }

    public ExternalCondition(String id, ComparisonOperator operator, Object value) {
        this.id = id;
        this.operator = operator;
        this.value = value;
    }

    public String id() {
        return id;
    }

    public ExternalCondition id(String id) {
        this.id = id;
        return this;
    }

    public Object value() {
        return value;
    }

    public ExternalCondition value(Object value) {
        this.value = value;
        return this;
    }

    public ComparisonOperator operator() {
        return operator;
    }

    public ExternalCondition operator(ComparisonOperator operator) {
        this.operator = operator;
        return this;
    }

    @Override
    public List<String> getExternalIDs() {
        List<String> list = new ArrayList<>();
        list.add(id);
        return list;
    }

    @Override
    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        return false;
    }

    @Override
    public String toString() {
        if (value instanceof String) {
            return "@" + id + " " + operator.toString() + " \"" + value + "\"";
        }

        return "@" + id + " " + operator.toString() + " " + value.toString();
    }

//    public static ExternalCondition from(String expression) {
//        String[] a = expression.split(" ");
//        if (a.length != 3) {
//            throw new IllegalArgumentException("expression invalid");
//        }
//
//        String id = a[0];
//        if (! a[0].startsWith("@")) {
//            throw new IllegalArgumentException("expression invalid");
//        }
//
//        id = id.replace("@", "");
//
//        ComparisonOperator operator = ComparisonOperator.fromString(a[1]);
//        Object value = AbstractCondition.decodeValue(a[2]);
//        if (value == null) {
//            throw new IllegalArgumentException("expression invalid");
//        }
//
//        return new ExternalCondition(id, operator, value);
//    }
}
