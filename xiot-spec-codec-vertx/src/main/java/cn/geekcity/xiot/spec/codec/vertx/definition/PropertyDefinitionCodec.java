package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.PropertyDefinition;
import cn.geekcity.xiot.spec.definition.property.ValueLength;
import cn.geekcity.xiot.spec.definition.property.ValueList;
import cn.geekcity.xiot.spec.definition.property.ValueRange;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class PropertyDefinitionCodec {

    private PropertyDefinitionCodec() {
    }

//    public static <T extends DataValue<?>> List<PropertyDefinition<T>> decode(List<JsonObject> array) {
//        return array.stream().map(PropertyDefinitionCodec::decode).collect(Collectors.toList());
//    }

//    public static <T extends DataValue<?>> List<JsonObject> encode(List<PropertyDefinition<T>> list) {
//        return list.stream().map(PropertyDefinitionCodec::encode).collect(Collectors.toList());
//    }

    public static <T> PropertyDefinition<T> decode(JsonObject o) {
        PropertyDefinition<T> def = new PropertyDefinition<T>();

        def.lifecycle(Lifecycle.of(o.getString(Spec.LIFECYCLE, "")));
        def.type(PropertyType.parse(o.getString(Spec.TYPE, "")));
        def.description(DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION)));
        def.format(DataFormat.from(o.getString(Spec.FORMAT, "")));
        def.access(AccessCodec.decode(o.getJsonArray(Spec.ACCESS)));
        def.unit(o.getString(Spec.UNIT, null));
        Object scale = o.getValue(Spec.SCALE);
        if (scale instanceof Number) {
            if (((Number) scale).doubleValue() <= 0) {
                throw new IllegalArgumentException("scale must be positive: " + scale);
            }
            def.scale((Number) scale);
        }

        switch (def.format()) {
            case COMBINATION:
                def.members(decodeTypes(o.getJsonArray(Spec.MEMBERS, new JsonArray())));
                break;

            case ARRAY:
                def.element(ElementDefinitionCodec.decode(o.getJsonObject(Spec.ELEMENT)));
                break;

            default:
                if (o.containsKey(Spec.VALUE_LIST) && o.containsKey(Spec.VALUE_RANGE)) {
                    throw new IllegalArgumentException("value-list & value-range both exist!");
                }

                if (o.containsKey(Spec.VALUE_LIST)) {
                    def.constraintValue(ValueListCodec.decode(def.format(), o.getJsonArray(Spec.VALUE_LIST)));
                }

                if (o.containsKey(Spec.VALUE_RANGE)) {
                    def.constraintValue(ValueRangeCodec.decode(def.format(), o.getJsonArray(Spec.VALUE_RANGE)));
                }

                if (o.containsKey(Spec.VALUE_LENGTH)) {
                    def.constraintValue(ValueLengthCodec.decode(o.getJsonArray(Spec.VALUE_LENGTH)));
                }
                break;
        }

        if (def.format().requiresScale() && def.scale() == null) {
            throw new IllegalArgumentException("scale is required for format: " + def.format());
        }

        return def;
    }

    public static <T> JsonObject encode(PropertyDefinition<T> def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        o.put(Spec.FORMAT, def.format().toString());
        o.put(Spec.ACCESS, new JsonArray(def.access().toList()));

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

    private static List<PropertyType> decodeTypes(JsonArray array) {
        List<PropertyType> types = new ArrayList<>();

        for (Object o : array) {
            if (o instanceof String) {
                types.add(new PropertyType((String)o));
            }
        }

        return types;
    }

    private static JsonArray encodeTypes(List<PropertyType> types) {
        return new JsonArray(types.stream().map(Urn::toString).collect(Collectors.toList()));
    }
}