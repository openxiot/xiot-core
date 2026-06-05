package cn.geekcity.xiot.spec.rule.condition;

import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.rule.condition.operator.compare.Comparator;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.PropertyID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PropertyCondition extends AbstractCondition {

    private static final String TAG = PropertyCondition.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);
    private PropertyID pid;
    private ComparisonOperator operator;
    private Object value;

    public PropertyCondition() {
    }

    public PropertyCondition(PropertyID pid, ComparisonOperator operator, Object value) {
        this.pid = pid;
        this.operator = operator;
        this.value = value;
    }

    public PropertyID pid() {
        return pid;
    }

    public PropertyCondition pid(PropertyID pid) {
        this.pid = pid;
        return this;
    }

    public ComparisonOperator operator() {
        return operator;
    }

    public PropertyCondition operator(ComparisonOperator operator) {
        this.operator = operator;
        return this;
    }

    public Object value() {
        return value;
    }

    public PropertyCondition value(Object value) {
        this.value = value;
        return this;
    }

    @Override
    public String toString() {
        if (value instanceof String) {
            return pid.toString() + " " + operator.toString() + " \"" + value.toString() + "\"";
        }

        return pid.toString() + " " + operator.toString() + " " + value.toString();
    }

    @Override
    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        Object propertyValue = propertyValues.get(pid);
        if (propertyValue == null) {
            logger.debug("check [" + this + "] failed, propertyValue not found: " + pid);
            return false;
        }

        boolean result = Comparator.compare(operator, propertyValue, this.value);
        logger.debug("[" + this + "] check (" + propertyValue + ") => " + result);

        return result;
    }

    @Override
    public List<PropertyID> getPropertyIDs() {
        List<PropertyID> list = new ArrayList<>();
        list.add(pid);
        return list;
    }
}