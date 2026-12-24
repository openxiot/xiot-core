package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueDefinition;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmap8;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmap16;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmap32;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmask8;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmask16;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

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
                ValueDefinition<T> value = ValueListCodec.decode(format, (JSONObject)x);
                values.add(value);
            }
        }

        return new ValueList<>(values);
    }

    private static <T> ValueDefinition<T> decode(DataFormat format, JSONObject object) {
        Object value = object.get(Spec.VALUE);
        if (value == null && object.containsKey(Spec.BIT)) {
            value = object.get(Spec.BIT);
        }
        return new ValueDefinition<>(format, value, DescriptionCodec.decode(object.get(Spec.DESCRIPTION)));
    }

    public static <T> JSONArray encode(ValueList<T> list) {
        JSONArray array = new JSONArray();

        for (ValueDefinition<T> x : list.values()) {
            JSONObject o = new JSONObject();
            if (isBitmap(x.value())) {
                o.put(Spec.BIT, x.value().rawValue());
            } else {
                o.put(Spec.VALUE, x.value().rawValue());
            }
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(x.description()));

            array.put(o);
        }

        return array;
    }

    private static boolean isBitmap(DataValue<?> value) {
        return value instanceof Vbitmap8 || value instanceof Vbitmap16 || value instanceof Vbitmap32
                || value instanceof Vbitmask8 || value instanceof Vbitmask16;
    }
}