package cn.geekcity.xiot.spec.codec.fastjson.definition;

import cn.geekcity.xiot.spec.definition.property.ValueLength;
import com.alibaba.fastjson.JSONArray;

public final class ValueLengthCodec {

    private ValueLengthCodec() {
    }

    public static <T> ValueLength<T> decode(JSONArray array) {
        return new ValueLength<>(array.getInteger(0), array.getInteger(1));
    }

    public static <T> JSONArray encode(ValueLength<T> range) {
        JSONArray jsonArray = new JSONArray();
        jsonArray.addAll(range.toList());
        return jsonArray;
    }
}