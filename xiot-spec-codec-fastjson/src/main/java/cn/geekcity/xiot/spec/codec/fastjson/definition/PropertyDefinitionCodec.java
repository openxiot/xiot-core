package cn.geekcity.xiot.spec.codec.fastjson.definition;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.PropertyDefinition;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class PropertyDefinitionCodec {

    private PropertyDefinitionCodec() {
    }

    public static <T> PropertyDefinition<T> decode(JSONObject o) {
        PropertyDefinition<T> def = new PropertyDefinition<T>();

        def.type(PropertyType.parse(FastJsonUtil.getStringWithDefault(o, Spec.TYPE, "")));
        def.description(DescriptionCodec.decode(o.get(Spec.DESCRIPTION)));
        def.format(DataFormat.from(FastJsonUtil.getStringWithDefault(o, Spec.FORMAT, "")));
        def.access(AccessCodec.decode(o.getJSONArray(Spec.ACCESS)));
        def.unit(FastJsonUtil.getStringWithDefault(o, Spec.UNIT, null));
        Object scale = o.get(Spec.SCALE);
        if (scale instanceof Number) {
            def.scale((Number) scale);
        }

        switch (def.format()) {
            case COMBINATION:
                def.members(decodeTypes(o.getJSONArray(Spec.MEMBERS)));
                break;

            case ARRAY:
                def.element(ElementDefinitionCodec.decode(o.getJSONObject(Spec.ELEMENT)));
                break;

            default:
                if (o.containsKey(Spec.VALUE_LIST) && o.containsKey(Spec.VALUE_RANGE)) {
                    throw new IllegalArgumentException("value-list & value-range both exist!");
                }

                if (o.containsKey(Spec.VALUE_LIST)) {
                    def.constraintValue(ValueListCodec.decode(def.format(), o.getJSONArray(Spec.VALUE_LIST)));
                }

                if (o.containsKey(Spec.VALUE_RANGE)) {
                    def.constraintValue(ValueRangeCodec.decode(def.format(), o.getJSONArray(Spec.VALUE_RANGE)));
                }

                if (o.containsKey(Spec.VALUE_LENGTH)) {
                    def.constraintValue(ValueLengthCodec.decode(o.getJSONArray(Spec.VALUE_LENGTH)));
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
        o.put(Spec.ACCESS, JSON.toJSON(def.access().toList()));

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

        if (def.element() != null) {
            o.put(Spec.ELEMENT, ElementDefinitionCodec.encode(def.element()));
        }

        if (!def.members().isEmpty()) {
            o.put(Spec.MEMBERS, encodeTypes(def.members()));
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

        JSONArray array = new JSONArray();
        array.addAll(list);

        return array;
    }
}