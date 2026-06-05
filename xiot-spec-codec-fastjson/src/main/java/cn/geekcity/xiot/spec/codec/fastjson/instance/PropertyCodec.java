package cn.geekcity.xiot.spec.codec.fastjson.instance;

import cn.geekcity.xiot.spec.definition.property.ValueLength;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.definition.*;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.instance.Property;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class PropertyCodec {

    private PropertyCodec() {
    }

    public static <T> List<Property<T>> decode(JSONArray array) {
        List<Property<T>> properties = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                properties.add(decode(array.getJSONObject(i)));
            }
        }

        return properties;
    }

    public static <T> Property<T> decode(JSONObject object) {
        Property<T> p = new Property<>();

        p.iid(object.getIntValue(Spec.IID));
        p.type(PropertyType.parse(object.getString(Spec.TYPE)));
        p.description(DescriptionCodec.decode(object.get(Spec.DESCRIPTION)));
        p.format(DataFormat.from(object.getString(Spec.FORMAT)));
        p.access(AccessCodec.decode(object.getJSONArray(Spec.ACCESS)));
        p.unit(object.getString(Spec.UNIT));

        switch (p.format()) {
            case COMBINATION:
                p.members(decodeIIDs(object.getJSONArray(Spec.MEMBERS)));
                break;

            case ARRAY:
                p.element(ElementCodec.decode(object.getJSONObject(Spec.ELEMENT)));
                break;

            default:
                if (object.containsKey(Spec.VALUE_LIST) && object.containsKey(Spec.VALUE_RANGE)) {
                    throw new IllegalArgumentException("value-list & value-range both exist!");
                }

                if (object.containsKey(Spec.VALUE_LIST)) {
                    p.constraintValue(ValueListCodec.decode(p.format(), object.getJSONArray(Spec.VALUE_LIST)));
                }

                if (object.containsKey(Spec.VALUE_RANGE)) {
                    p.constraintValue(ValueRangeCodec.decode(p.format(), object.getJSONArray(Spec.VALUE_RANGE)));
                }

                if (object.containsKey(Spec.VALUE_LENGTH)) {
                    p.constraintValue(ValueLengthCodec.decode(object.getJSONArray(Spec.VALUE_LENGTH)));
                }
                break;
        }

        p.initializeValue();
        p.defaultValue(object.getOrDefault(Spec.DEFAULT_VALUE, null));

        return p;
    }

    public static <T> JSONObject encode(Property<T> p) {
        JSONObject o = new JSONObject();
        o.put(Spec.IID, p.iid());
        o.put(Spec.TYPE, p.type().toString());

        if (!p.description().isEmpty()) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(p.description()));
        }

        o.put(Spec.FORMAT, p.format().toString());
        o.put(Spec.ACCESS, JSON.toJSON(p.access().toList()));

        if (p.constraintValue() != null) {
            if (p.constraintValue() instanceof ValueList) {
                o.put(Spec.VALUE_LIST, ValueListCodec.encode((ValueList<?>) p.constraintValue()));
            } else if (p.constraintValue() instanceof ValueRange) {
                o.put(Spec.VALUE_RANGE, ValueRangeCodec.encode((ValueRange<?>) p.constraintValue()));
            } else if (p.constraintValue() instanceof ValueLength) {
                o.put(Spec.VALUE_LENGTH, ValueLengthCodec.encode((ValueLength<T>) p.constraintValue()));
            }
        }

        if (p.unit() != null) {
            o.put(Spec.UNIT, p.unit());
        }

        if (!p.members().isEmpty()) {
            o.put(Spec.MEMBERS, encodeIIDs(p.members()));
        }

        if (p.element() != null) {
            o.put(Spec.ELEMENT, ElementCodec.encode(p.element()));
        }

        if (p.defaultValue() != null) {
            o.put(Spec.DEFAULT_VALUE, p.defaultValue().rawValue());
        }

        return o;
    }

    private static List<Integer> decodeIIDs(JSONArray array) {
        List<Integer> types = new ArrayList<>();

        for (Object o : array) {
            if (o instanceof Integer) {
                types.add((Integer)o);
            }
        }

        return types;
    }

    private static JSONArray encodeIIDs(List<Integer> types) {
        JSONArray array = new JSONArray();
        array.addAll(types);
        return array;
    }
}