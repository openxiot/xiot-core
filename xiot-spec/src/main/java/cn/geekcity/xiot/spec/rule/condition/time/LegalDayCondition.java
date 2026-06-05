package cn.geekcity.xiot.spec.rule.condition.time;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.rule.condition.ExternalCondition;
import cn.geekcity.xiot.spec.rule.condition.ExternalType;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.time.day.legal.LegalDay;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.time.day.legal.LegalDayFactory;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.Calendar;
import java.util.Map;

public class LegalDayCondition extends ExternalCondition {

    public LegalDayCondition(LegalDay day) {
        super(ExternalType.LEGAL_DAY, ComparisonOperator.EQUAL, day);
    }

    public LegalDayCondition(String value) {
        super(ExternalType.LEGAL_DAY, ComparisonOperator.EQUAL, LegalDayFactory.create(value));
    }

    public LegalDay day() {
        if (super.value() instanceof LegalDay) {
            return (LegalDay) super.value();
        }

        return null;
    }

    @Override
    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        return day().check(year, month, dayOfMonth, dayOfWeek, service);
    }

    @Override
    public String toString() {
        return "@" + super.id() + " " + super.operator().toString() + " \"" + super.value() + "\"";
    }
}