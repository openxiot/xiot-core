package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSONArray;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;

import java.util.ArrayList;

/**
 * @author ouyang
 */
public final class ValueRangeCodec {

    private ValueRangeCodec() {

    }

    public static <T> ValueRange<T> decode(DataFormat format, JSONArray array) {
        return new ValueRange<>(format, new ArrayList<>(array));
    }

    public static <T> JSONArray encode(ValueRange<T> range) {
        return new JSONArray(range.toList());
    }
}