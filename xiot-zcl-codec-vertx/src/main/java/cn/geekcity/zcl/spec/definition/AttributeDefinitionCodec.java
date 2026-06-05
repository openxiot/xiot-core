package cn.geekcity.zcl.spec.definition;

import cn.geekcity.zcl.spec.constant.Spec;
import cn.geekcity.zcl.spec.definition.attribute.ValueList;
import cn.geekcity.zcl.spec.definition.attribute.ValueRange;
import cn.geekcity.zcl.spec.definition.attribute.data.DataFormat;
import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;
import cn.geekcity.zcl.spec.definition.type.AttributeType;
import cn.geekcity.zcl.spec.definition.type.Urn;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class AttributeDefinitionCodec {

    public static List<AttributeDefinition> decode(List<JsonObject> array) {
        return array.stream().map(AttributeDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static List<JsonObject> encode(List<AttributeDefinition> list) {
        return list.stream().map(AttributeDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static AttributeDefinition decode(JsonObject object) {
        AttributeDefinition def = new AttributeDefinition();

        def.type(AttributeType.parse(object.getString(Spec.TYPE, "")));
        def.format(DataFormat.from(object.getString(Spec.FORMAT, "")));
        def.access(AccessCodec.decode(object.getJsonArray(Spec.ACCESS)));
        def.bits(BitDefinitionCodec.decode(object.getJsonArray(Spec.BITS, null)));
        def.length(LengthCodec.decode(object.getJsonArray(Spec.LENGTH, null)));

        if (object.containsKey(Spec.VALUE_LIST) && object.containsKey(Spec.VALUE_RANGE)) {
            throw new IllegalArgumentException("value-list & value-range both exist!");
        }

        if (object.containsKey(Spec.VALUE_LIST)) {
            def.constraintValue(ValueListCodec.decode(def.format(), object.getJsonArray(Spec.VALUE_LIST)));
        }

        if (object.containsKey(Spec.VALUE_RANGE)) {
            def.constraintValue(ValueRangeCodec.decode(def.format(), object.getJsonArray(Spec.VALUE_RANGE)));
        }

        if (object.containsKey(Spec.DEFAULT_VALUE)) {
            def.defaultValue(def.format().createValue(object.getValue(Spec.DEFAULT_VALUE)));
        }

        return def;
    }

    public static JsonObject encode(AttributeDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.FORMAT, def.format().toString());
        o.put(Spec.ACCESS, new JsonArray(def.access().toList()));

        if (def.constraintValue() != null) {
            if (def.constraintValue() instanceof ValueList) {
                o.put(Spec.VALUE_LIST, ValueListCodec.encode((ValueList) def.constraintValue()));
            } else if (def.constraintValue() instanceof ValueRange) {
                o.put(Spec.VALUE_RANGE, ValueRangeCodec.encode((ValueRange) def.constraintValue()));
            }
        }

        if (def.length() != null) {
            o.put(Spec.LENGTH, LengthCodec.encode(def.length()));
        }

        if (def.bits().size() > 0) {
            o.put(Spec.BITS, BitDefinitionCodec.encode(def.bits()));
        }

        if (def.defaultValue() != null) {
            if (def.defaultValue() instanceof DataValue) {
                DataValue defaultValue = (DataValue) def.defaultValue();
                o.put(Spec.DEFAULT_VALUE, defaultValue.getObjectValue());
            }
        }

        return o;
    }

    private static List<AttributeType> decodeTypes(JsonArray array) {
        List<AttributeType> types = new ArrayList<>();

        for (Object o : array) {
            if (o instanceof String) {
                types.add(new AttributeType((String)o));
            }
        }

        return types;
    }

    private static JsonArray encodeTypes(List<AttributeType> types) {
        return new JsonArray(types.stream().map(Urn::toString).collect(Collectors.toList()));
    }
}
