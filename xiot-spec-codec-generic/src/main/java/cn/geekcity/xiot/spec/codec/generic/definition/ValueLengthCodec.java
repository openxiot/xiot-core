package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.definition.property.ValueLength;
import org.json.JSONArray;

public final class ValueLengthCodec {

    private ValueLengthCodec() {
    }

    public static <T> ValueLength<T> decode(JSONArray array) {
        Integer minLength = null, maxLength = null;

        if (array.length() == 1) {
            minLength = array.getInt(0);
        } else if (array.length() >=2 ) {
            minLength = array.getInt(0);
            maxLength = array.getInt(1);
        }

        return new ValueLength<>(minLength, maxLength);
    }

    public static <T> JSONArray encode(ValueLength<T> range) {
        return new JSONArray(range.toList());
    }
}