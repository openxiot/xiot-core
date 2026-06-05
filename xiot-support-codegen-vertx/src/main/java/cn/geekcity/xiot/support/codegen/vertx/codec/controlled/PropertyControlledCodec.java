package cn.geekcity.xiot.support.codegen.vertx.codec.controlled;

import cn.geekcity.xiot.spec.codec.vertx.instance.PropertyCodec;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.PropertyControlled;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class PropertyControlledCodec {

    private PropertyControlledCodec() {
    }

    public static <T> List<Property<T>> decode(JsonArray array) {
        List<Property<T>> properties = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                properties.add(decode(array.getJsonObject(i)));
            }
        }

        return properties;
    }

    private static <T> PropertyControlled<T> decode(JsonObject object) {
        return new PropertyControlled<>(PropertyCodec.decode(object));
    }

    public static JsonObject encode(PropertyControlled<?> property) {
        return PropertyCodec.encode(property);
    }
}
