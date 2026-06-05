package cn.geekcity.xiot.spec.rule.condition;

import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.time.service.DayService;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class AbstractCondition {

    public boolean contains(Class<?> clazz) {
        return this.getClass().equals(clazz);
    }

    public AbstractCondition get(Class<?> clazz) {
        if (this.getClass().equals(clazz)) {
            return this;
        }

        return null;
    }

    public abstract boolean check(Map<String, Object> externalValues, Map<PropertyID, Object> propertyValues, EventOperation event, DayService service);

    public List<PropertyID> getPropertyIDs() {
        return new ArrayList<>();
    }

    public List<String> getExternalIDs() {
        return new ArrayList<>();
    }

//    public static Object decodeValue(String value) {
//        if ("true".equals(value)) {
//            return true;
//        }
//
//        if ("false".equals(value)) {
//            return false;
//        }
//
//        if (value.matches("^-?[1-9]\\d*$")) {
//            return Integer.valueOf(value);
//        }
//
//        if (value.matches("^-?([1-9]\\d*\\.\\d*|0\\.\\d*[1-9]\\d*|0?\\.0+|0)$")) {
//            return Float.valueOf(value);
//        }
//
////        if (value.matches("^\"(.)*\"$")) {
//        if (value.length() > 2 && value.startsWith("\"") && value.endsWith("\"")) {
//            return value.substring(1, value.length() - 1);
//        }
//
//        return null;
//    }
}
