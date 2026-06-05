package cn.geekcity.xiot.spec.codec.fastjson.definition.type;

import com.alibaba.fastjson.JSONArray;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class PropertyTypeCodec {

    private PropertyTypeCodec() {

    }

    public static List<PropertyType> decode(JSONArray array) {
        List<PropertyType> types = new ArrayList<>();

        if (array == null) {
            return types;
        }

        for (Object o : array) {
            if (o instanceof String) {
                types.add(PropertyType.parse((String)o));
            }
        }

        return types;
    }

    public static JSONArray encode(List<PropertyType> list) {
        JSONArray array = new JSONArray();

        for (PropertyType type : list) {
            array.add(type.toString());
        }

        return array;
    }
}