package cn.geekcity.xiot.support.codegen.vertx.codec.controller;

import java.util.ArrayList;
import java.util.List;

import cn.geekcity.xiot.spec.codec.vertx.instance.PropertyCodec;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.PropertyController;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public class PropertyControllerCodec {

    private PropertyControllerCodec() {
    }

    public static <T> List<PropertyController<T>> decode(JsonArray array) {
        List<PropertyController<T>> properties = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                properties.add(decode(array.getJsonObject(i)));
            }
        }

        return properties;
    }

    private static <T> PropertyController<T> decode(JsonObject object) {
        return new PropertyController<>(PropertyCodec.decode(object));
    }

    public static JsonObject encode(PropertyController<?> property) {
        return PropertyCodec.encode(property);
    }
}
