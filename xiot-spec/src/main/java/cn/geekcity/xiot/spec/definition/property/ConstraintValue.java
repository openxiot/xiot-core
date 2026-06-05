package cn.geekcity.xiot.spec.definition.property;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

public interface ConstraintValue<T> {

    boolean validate(DataValue<T> value);
}