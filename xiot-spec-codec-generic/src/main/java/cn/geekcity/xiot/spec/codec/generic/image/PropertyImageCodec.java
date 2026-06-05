package cn.geekcity.xiot.spec.codec.generic.image;

import cn.geekcity.xiot.spec.codec.generic.instance.PropertyCodec;
import cn.geekcity.xiot.spec.image.PropertyImage;
import cn.geekcity.xiot.spec.instance.Property;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class PropertyImageCodec {

    private PropertyImageCodec() {
    }

    public static <T> List<PropertyImage<T>> decode(JSONArray array) {
        List<PropertyImage<T>> properties = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                PropertyImage<T> p = decode(array.getJSONObject(i));
                properties.add(p);
            }
        }

        return properties;
    }

    private static <T> PropertyImage<T> decode(JSONObject object) {
        Property<T> p = PropertyCodec.decode(object);
        return new PropertyImage<>(p);
    }

    public static <T> JSONObject encode(PropertyImage<T> property) {
        return PropertyCodec.encode(property);
    }
}