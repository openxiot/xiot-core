package cn.geekcity.xiot.spec.definition.property;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

// 待研究
@Deprecated
public class ValueRegex<T> implements ConstraintValue<T> {

    @Override
    public boolean validate(DataValue<T> value) {
        return false;
    }
}