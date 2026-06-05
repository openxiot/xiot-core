package cn.geekcity.zcl.spec.definition;

import cn.geekcity.zcl.spec.definition.attribute.Length;
import io.vertx.core.json.JsonArray;

import java.util.stream.Collectors;

public final class LengthCodec {

    public static Length decode(JsonArray array) {
        if (array != null) {
            return Length.valueOf(array.stream().collect(Collectors.toList()));
        }

        return null;
    }

    public static JsonArray encode(Length length) {
        return new JsonArray(length.toList());
    }
}
