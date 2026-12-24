package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.PropertyDefinition;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class PropertyDefinitionCodec {

    private PropertyDefinitionCodec() {
    }

    public static <T> PropertyDefinition<T> decode(JSONObject o) {
        PropertyDefinition<T> def = new PropertyDefinition<T>();

        def.lifecycle(Lifecycle.of(o.optString(Spec.LIFECYCLE, "")));
        def.type(PropertyType.parse(o.optString(Spec.TYPE, "")));
        def.description(DescriptionCodec.decode(o.get(Spec.DESCRIPTION)));
        def.format(DataFormat.from(o.optString(Spec.FORMAT, "")));
        def.access(AccessCodec.decode(o.optJSONArray(Spec.ACCESS)));
        def.unit(o.optString(Spec.UNIT, null));
        Object scale = o.opt(Spec.SCALE);
        if (scale instanceof Number) {
            def.scale((Number) scale);
        }

        switch (def.format()) {
            case COMBINATION:
                def.members(decodeTypes(o.optJSONArray(Spec.MEMBERS)));
                break;

            case ARRAY:
                def.element(ElementDefinitionCodec.decode(o.optJSONObject(Spec.ELEMENT)));
                break;

            default:
                if (o.has(Spec.VALUE_LIST) && o.has(Spec.VALUE_RANGE)) {
                    throw new IllegalArgumentException("value-list & value-range both exist!");
                }

                if (o.has(Spec.VALUE_LIST)) {
                    ValueList<T> values = ValueListCodec.decode(def.format(), o.getJSONArray(Spec.VALUE_LIST));
                    def.constraintValue(values);
                }

                if (o.has(Spec.VALUE_RANGE)) {
                    ValueRange<T> values = ValueRangeCodec.decode(def.format(), o.getJSONArray(Spec.VALUE_RANGE));
                    def.constraintValue(values);
                }

                if (o.has(Spec.VALUE_LENGTH)) {
                    ValueLength<T> values = ValueLengthCodec.decode(o.getJSONArray(Spec.VALUE_LENGTH));
                    def.constraintValue(values);
                }
                break;
        }

        if (def.format().requiresScale() && def.scale() == null) {
            throw new IllegalArgumentException("scale is required for format: " + def.format());
        }

        return def;
    }

    public static <T> JSONObject encode(PropertyDefinition<T> def) {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        o.put(Spec.FORMAT, def.format().toString());
        o.put(Spec.ACCESS, new JSONArray(def.access().toList()));

        if (def.constraintValue() != null) {
            if (def.constraintValue() instanceof ValueList) {
                o.put(Spec.VALUE_LIST, ValueListCodec.encode((ValueList<?>) def.constraintValue()));
            } else if (def.constraintValue() instanceof ValueRange) {
                o.put(Spec.VALUE_RANGE, ValueRangeCodec.encode((ValueRange<?>) def.constraintValue()));
            } else if (def.constraintValue() instanceof ValueLength) {
                o.put(Spec.VALUE_LENGTH, ValueLengthCodec.encode((ValueLength<?>) def.constraintValue()));
            }
        }

        if (def.unit() != null) {
            o.put(Spec.UNIT, def.unit());
        }

        if (def.scale() != null) {
            o.put(Spec.SCALE, def.scale());
        }

        if (!def.members().isEmpty()) {
            o.put(Spec.MEMBERS, encodeTypes(def.members()));
        }

        if (def.element() != null) {
            o.put(Spec.ELEMENT, ElementDefinitionCodec.encode(def.element()));
        }

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }

    private static List<PropertyType> decodeTypes(JSONArray array) {
        List<PropertyType> types = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof String) {
                    types.add(new PropertyType((String) o));
                }
            }
        }

        return types;
    }

    private static JSONArray encodeTypes(List<PropertyType> types) {
        List<String> list = new ArrayList<>();

        for (PropertyType type : types) {
            list.add(type.toString());
        }

        return new JSONArray(list);
    }
}