package cn.geekcity.xiot.spec.codec.generic.instance;

import cn.geekcity.xiot.spec.codec.generic.definition.*;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.instance.Property;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class PropertyCodec {

    private PropertyCodec() {
    }

    public static <T> List<Property<T>> decode(JSONArray array) {
        List<Property<T>> properties = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                Property<T> property = decode(array.getJSONObject(i));
                properties.add(property);
            }
        }

        return properties;
    }

    public static <T> Property<T> decode(JSONObject object) {
        Property<T> p = new Property<>();

        p.iid(object.optInt(Spec.IID, 0));
        p.type(PropertyType.parse(object.optString(Spec.TYPE, "")));
        p.description(DescriptionCodec.decode(object.get(Spec.DESCRIPTION)));
        p.format(DataFormat.from(object.optString(Spec.FORMAT, "")));
        p.access(AccessCodec.decode(object.optJSONArray(Spec.ACCESS, new JSONArray())));
        p.unit(object.optString(Spec.UNIT, null));

        switch (p.format()) {
            case COMBINATION:
                p.members(decodeIIDs(object.optJSONArray(Spec.MEMBERS)));
                break;

            case ARRAY:
                p.element(ElementCodec.decode(object.optJSONObject(Spec.ELEMENT)));
                break;

            default:
                if (object.has(Spec.VALUE_LIST) && object.has(Spec.VALUE_RANGE)) {
                    throw new IllegalArgumentException("value-list & value-range both exist!");
                }

                if (object.has(Spec.VALUE_LIST)) {
                    ValueList<T> values = ValueListCodec.decode(p.format(), object.optJSONArray(Spec.VALUE_LIST));
                    p.constraintValue(values);
                }

                if (object.has(Spec.VALUE_RANGE)) {
                    ValueRange<T> values = ValueRangeCodec.decode(p.format(), object.optJSONArray(Spec.VALUE_RANGE));
                    p.constraintValue(values);
                }

                if (object.has(Spec.VALUE_LENGTH)) {
                    ValueLength<T> values = ValueLengthCodec.decode(object.optJSONArray(Spec.VALUE_LENGTH));
                    p.constraintValue(values);
                }
                break;
        }

        p.initializeValue();
        p.defaultValue(object.opt(Spec.DEFAULT_VALUE));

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
        o.put(Spec.ACCESS, new JSONArray(p.access().toList()));

        if (p.constraintValue() != null) {
            if (p.constraintValue() instanceof ValueList) {
                o.put(Spec.VALUE_LIST, ValueListCodec.encode((ValueList<?>) p.constraintValue()));
            } else if (p.constraintValue() instanceof ValueRange) {
                o.put(Spec.VALUE_RANGE, ValueRangeCodec.encode((ValueRange<?>) p.constraintValue()));
            } else if (p.constraintValue() instanceof ValueLength) {
                o.put(Spec.VALUE_LENGTH, ValueLengthCodec.encode((ValueLength<?>) p.constraintValue()));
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
        return new JSONArray(types);
    }
}