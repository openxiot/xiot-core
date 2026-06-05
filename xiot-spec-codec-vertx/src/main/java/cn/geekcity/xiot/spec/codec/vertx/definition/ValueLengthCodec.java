package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.definition.property.ValueLength;
import io.vertx.core.json.JsonArray;

public final class ValueLengthCodec {

    private ValueLengthCodec() {
    }

    public static <T> ValueLength<T> decode(JsonArray array) {
        return new ValueLength<>(array.getInteger(0), array.getInteger(1));
    }

    public static <T> JsonArray encode(ValueLength<T> range) {
        return new JsonArray(range.toList());
    }
}