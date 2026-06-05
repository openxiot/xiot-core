package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class ValueRangeCodec {

    private ValueRangeCodec() {

    }

    public static <T> ValueRange<T> decode(DataFormat format, JSONArray array) {
        List<Object> list = new ArrayList<>();

        for (int i = 0; i < array.length(); i++) {
            Object o = array.get(i);
            list.add(o);
        }

        return new ValueRange<>(format, list);
    }

    public static <T> JSONArray encode(ValueRange<T> range) {
        List<Object> l = range.toList();
        return new JSONArray(l);
    }
}