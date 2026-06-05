package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueDefinition;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ValueListCodec {

    private ValueListCodec() {

    }

    public static <T> ValueList<T> decode(DataFormat format, JSONArray array) {
        List<ValueDefinition<T>> values = new ArrayList<>();

        for (Object x : array) {
            if (x instanceof JSONObject) {
                values.add(ValueListCodec.decode(format, (JSONObject) x));
            } else if (x instanceof Map) {
                values.add(ValueListCodec.decode(format, (JSONObject) JSONObject.toJSON(x)));
            }
        }

        return new ValueList<>(values);
    }

    private static <T> ValueDefinition<T> decode(DataFormat format, JSONObject object) {
        return new ValueDefinition<>(format, object.get(Spec.VALUE), DescriptionCodec.decode(object.get(Spec.DESCRIPTION)));
    }

    public static <T> JSONArray encode(ValueList<T> list) {
        JSONArray array = new JSONArray();

        for (ValueDefinition<T> x : list.values()) {
            JSONObject o = new JSONObject();
            o.put(Spec.VALUE, x.value().rawValue());
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(x.description()));

            array.add(o);
        }

        return array;
    }
}