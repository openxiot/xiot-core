package cn.geekcity.xiot.spec.rule.condition;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.Map;

/**
 * only for RuleEditor
 */
public class ManualCondition extends AbstractCondition {

    @Override
    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        return false;
    }
}
