package cn.geekcity.zcl.spec.definition;

import cn.geekcity.zcl.spec.definition.attribute.ValueRange;
import cn.geekcity.zcl.spec.definition.attribute.data.DataFormat;
import io.vertx.core.json.JsonArray;

import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ValueRangeCodec {

    private ValueRangeCodec() {
    }

    public static ValueRange decode(DataFormat format, JsonArray array) {
        return new ValueRange(format, array.stream().collect(Collectors.toList()));
    }

    public static JsonArray encode(ValueRange range) {
        return new JsonArray(range.toList());
    }
}