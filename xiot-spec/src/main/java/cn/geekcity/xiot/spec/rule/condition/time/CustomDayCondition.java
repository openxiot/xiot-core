package cn.geekcity.xiot.spec.rule.condition.time;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.rule.condition.ExternalCondition;
import cn.geekcity.xiot.spec.rule.condition.ExternalType;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.time.day.custom.CustomDay;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.Calendar;
import java.util.Map;

public class CustomDayCondition extends ExternalCondition {

    public CustomDayCondition(CustomDay day) {
        super(ExternalType.CUSTOM_DAY, ComparisonOperator.EQUAL, day);
    }

    public CustomDayCondition(String value) {
        super(ExternalType.CUSTOM_DAY, ComparisonOperator.EQUAL, CustomDay.of(value));
    }

    public CustomDay day() {
        if (super.value() instanceof CustomDay) {
            return (CustomDay) super.value();
        }

        return null;
    }

    @Override
    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        Calendar calendar = Calendar.getInstance();
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH) + 1;
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int year = calendar.get(Calendar.YEAR);
        return day().check(dayOfMonth, month, dayOfWeek, year);
    }

    @Override
    public String toString() {
        return "@" + super.id() + " " + super.operator().toString() + " \"" + super.value() + "\"";
    }
}
