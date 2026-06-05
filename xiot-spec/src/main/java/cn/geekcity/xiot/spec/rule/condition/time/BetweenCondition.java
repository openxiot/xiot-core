package cn.geekcity.xiot.spec.rule.condition.time;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.rule.condition.ExternalCondition;
import cn.geekcity.xiot.spec.rule.condition.ExternalType;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.time.between.Between;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.Calendar;
import java.util.Map;

public class BetweenCondition extends ExternalCondition {

    public BetweenCondition(Between between) {
        super(ExternalType.BETWEEN, ComparisonOperator.EQUAL, between);
    }

    public BetweenCondition(String value) {
        super(ExternalType.BETWEEN, ComparisonOperator.EQUAL, Between.of(value));
    }

    public Between between() {
        if (super.value() instanceof Between) {
            return (Between) super.value();
        }

        return null;
    }

    @Override
    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        Calendar calendar = Calendar.getInstance();
        int h = calendar.get(Calendar.HOUR_OF_DAY);
        int m = calendar.get(Calendar.MINUTE);
        int now = h * 60 + m;
        return between().validate(now);
    }

    @Override
    public String toString() {
        return "@" + super.id() + " " + super.operator().toString() + " \"" + super.value() + "\"";
    }
}