package cn.geekcity.zcl.spec.definition.attribute;

import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;

public interface ConstraintValue {

    boolean validate(DataValue value);
}