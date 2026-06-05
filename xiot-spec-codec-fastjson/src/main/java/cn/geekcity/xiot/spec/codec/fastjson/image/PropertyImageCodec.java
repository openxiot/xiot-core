package cn.geekcity.xiot.spec.codec.fastjson.image;

import cn.geekcity.xiot.spec.codec.fastjson.instance.PropertyCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.image.PropertyImage;

import java.util.ArrayList;
import java.util.List;

public final class PropertyImageCodec {

    private PropertyImageCodec() {
    }

    public static <T> List<PropertyImage<T>> decode(JSONArray array) {
        List<PropertyImage<T>> properties = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                properties.add(decode(array.getJSONObject(i)));
            }
        }

        return properties;
    }

    private static <T> PropertyImage<T> decode(JSONObject object) {
        return new PropertyImage<>(PropertyCodec.decode(object));
    }

    public static <T> JSONObject encode(PropertyImage<T> property) {
        return PropertyCodec.encode(property);
    }
}