package cn.geekcity.xiot.spec.rule.condition.time;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.rule.condition.ExternalCondition;
import cn.geekcity.xiot.spec.rule.condition.ExternalType;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.time.clock.Clock;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.Calendar;
import java.util.Map;

public class ClockCondition extends ExternalCondition {

    public ClockCondition(Clock clock) {
        super(ExternalType.CLOCK, ComparisonOperator.EQUAL, clock);
    }

    public ClockCondition(String value) {
        super(ExternalType.CLOCK, ComparisonOperator.EQUAL, Clock.of(value));
    }

    public Clock clock() {
        if (super.value() instanceof Clock) {
            return (Clock) super.value();
        }

        return null;
    }

    @Override
    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        Calendar calendar = Calendar.getInstance();
        int seconds = calendar.get(Calendar.SECOND);
        int minutes = calendar.get(Calendar.MINUTE);
        int hours = calendar.get(Calendar.HOUR_OF_DAY);
        return clock().check(seconds, minutes, hours);
    }

    @Override
    public String toString() {
        return "@" + super.id() + " " + super.operator().toString() + " \"" + super.value() + "\"";
    }
}
