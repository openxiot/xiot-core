package cn.geekcity.xiot.spec.codec.vertx.image;

import cn.geekcity.xiot.spec.codec.vertx.instance.PropertyCodec;
import cn.geekcity.xiot.spec.image.PropertyImage;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class PropertyImageCodec {

    private PropertyImageCodec() {
    }

    public static <T> List<PropertyImage<T>> decode(JsonArray array) {
        List<PropertyImage<T>> properties = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                properties.add(decode(array.getJsonObject(i)));
            }
        }

        return properties;
    }

    private static <T> PropertyImage<T> decode(JsonObject object) {
        return new PropertyImage<>(PropertyCodec.decode(object));
    }

    public static JsonObject encode(PropertyImage<?> property) {
        return PropertyCodec.encode(property);
    }
}