package cn.geekcity.xiot.spec.rule.condition;

import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.EventID;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * 事件发生，不需要匹配参数
 *
 * aaa.1.1 == {}
 *
 * 事件发生，需要匹配参数，参数需要相等，不比较大小。
 *
 * aaa.1.1 == {#1 = 100, 200, 300, #3 = 400, 500}
 */
public class EventCondition extends AbstractCondition {

    private EventID eid;
    private Map<Integer, ArgumentOperation> arguments = new HashMap<>();

    public EventCondition(EventID eid) {
        this.eid = eid;
    }

    public EventCondition(EventID eid, Collection<ArgumentOperation> arguments) {
        this.eid = eid;
        for (ArgumentOperation argument : arguments) {
            this.arguments.put(argument.piid(), argument);
        }
    }

    public EventCondition(EventID eid, Map<Integer, ArgumentOperation> arguments) {
        this.eid = eid;
        this.arguments = arguments;
    }

    public EventID eid() {
        return eid;
    }

    public EventCondition eid(EventID eid) {
        this.eid = eid;
        return this;
    }

    public Map<Integer, ArgumentOperation> arguments() {
        return arguments;
    }

    public EventCondition arguments(Map<Integer, ArgumentOperation> arguments) {
        this.arguments = arguments;
        return this;
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder();

        b.append(eid);
        b.append(" == {");

        int i = 1;
        int size = arguments.size();

        for (ArgumentOperation argument : arguments.values()) {
            b.append(argument);

            if (i < size) {
                b.append(", ");
            }

            i++;
        }

        b.append("}");

        return b.toString();
    }

    @Override
    public boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service) {
        if (! eid.equals(event.eid())) {
            return false;
        }

        if (!arguments.isEmpty()) {
            for (ArgumentOperation argument : arguments.values()) {
                ArgumentOperation o = event.arguments().get(argument.piid());
                if (o == null) {
                    return false;
                }

                if (o.values().size() != argument.values().size()) {
                    return false;
                }

                if (! o.values().equals(argument.values())) {
                    return false;
                }
            }
        }

        return true;
    }
}
