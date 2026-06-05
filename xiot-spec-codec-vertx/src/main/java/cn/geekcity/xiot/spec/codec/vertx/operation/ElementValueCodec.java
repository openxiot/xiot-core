package cn.geekcity.xiot.spec.codec.vertx.operation;

import io.vertx.core.json.JsonArray;

import java.util.List;

public class ElementValueCodec {

    private ElementValueCodec() {
    }

    public static List<?> decode(JsonArray array) {
        return array.getList();
    }

    public static JsonArray encode(List<?> value) {
        return new JsonArray(value);
    }
}
