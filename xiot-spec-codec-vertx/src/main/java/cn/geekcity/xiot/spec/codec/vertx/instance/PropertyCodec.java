package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.codec.vertx.definition.*;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.instance.Property;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class PropertyCodec {

    private PropertyCodec() {
    }

    public static <T> List<Property<T>> decode(JsonArray array) {
        List<Property<T>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    Property<T> property = decode((JsonObject) o);
                    list.add(property);
                }
            }
        }

        return list;
    }

    public static <T> Property<T> decode(JsonObject object) {
        Property<T> p = new Property<>();

        p.iid(object.getInteger(Spec.IID, 0));
        p.type(PropertyType.parse(object.getString(Spec.TYPE, "")));
        p.description(DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION)));
        p.format(DataFormat.from(object.getString(Spec.FORMAT, "")));
        p.access(AccessCodec.decode(object.getJsonArray(Spec.ACCESS, new JsonArray())));
        p.unit(object.getString(Spec.UNIT, null));

        switch (p.format()) {
            case COMBINATION:
                p.members(decodeIIDs(object.getJsonArray(Spec.MEMBERS, new JsonArray())));
                break;

            case ARRAY:
                p.element(ElementCodec.decode(object.getJsonObject(Spec.ELEMENT)));
                break;

            default:
                if (object.containsKey(Spec.VALUE_LIST) && object.containsKey(Spec.VALUE_RANGE)) {
                    throw new IllegalArgumentException("value-list & value-range both exist!");
                }

                if (object.containsKey(Spec.VALUE_LIST)) {
                    p.constraintValue(ValueListCodec.decode(p.format(), object.getJsonArray(Spec.VALUE_LIST)));
                }

                if (object.containsKey(Spec.VALUE_RANGE)) {
                    p.constraintValue(ValueRangeCodec.decode(p.format(), object.getJsonArray(Spec.VALUE_RANGE)));
                }

                if (object.containsKey(Spec.VALUE_LENGTH)) {
                    p.constraintValue(ValueLengthCodec.decode(object.getJsonArray(Spec.VALUE_LENGTH)));
                }
                break;
        }

        p.initializeValue();
        p.defaultValue(object.getValue(Spec.DEFAULT_VALUE, null));

        return p;
    }

    public static JsonObject encode(Property<?> p) {
        JsonObject o = new JsonObject();
        o.put(Spec.IID, p.iid());
        o.put(Spec.TYPE, p.type().toString());

        if (!p.description().isEmpty()) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(p.description()));
        }

        o.put(Spec.FORMAT, p.format().toString());
        o.put(Spec.ACCESS, new JsonArray(p.access().toList()));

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

    private static List<Integer> decodeIIDs(JsonArray array) {
        List<Integer> types = new ArrayList<>();

        for (Object o : array) {
            if (o instanceof Integer) {
                types.add((Integer)o);
            }
        }

        return types;
    }

    private static JsonArray encodeIIDs(List<Integer> types) {
        return new JsonArray(types);
    }
}