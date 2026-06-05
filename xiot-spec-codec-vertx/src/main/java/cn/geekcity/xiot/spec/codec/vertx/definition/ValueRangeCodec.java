package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import io.vertx.core.json.JsonArray;

import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ValueRangeCodec {

    private ValueRangeCodec() {
    }

    public static <T> ValueRange<T> decode(DataFormat format, JsonArray array) {
        return new ValueRange<>(format, array.stream().collect(Collectors.toList()));
    }

    public static <T> JsonArray encode(ValueRange<T> range) {
        return new JsonArray(range.toList());
    }
}