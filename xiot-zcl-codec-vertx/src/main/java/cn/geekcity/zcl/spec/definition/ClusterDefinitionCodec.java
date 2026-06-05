package cn.geekcity.zcl.spec.definition;

import cn.geekcity.zcl.spec.constant.Spec;
import cn.geekcity.zcl.spec.definition.type.AttributeType;
import cn.geekcity.zcl.spec.definition.type.AttributeTypeCodec;
import cn.geekcity.zcl.spec.definition.type.ClusterType;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.stream.Collectors;

public final class ClusterDefinitionCodec {

    public static List<ClusterDefinition> decode(List<JsonObject> array) {
        return array.stream().map(ClusterDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static List<JsonObject> encode(List<ClusterDefinition> list) {
        return list.stream().map(ClusterDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static ClusterDefinition decode(JsonObject object) {
        ClusterType type = ClusterType.parse(object.getString(Spec.TYPE, ""));
        List<AttributeType> requiredAttributes = AttributeTypeCodec.decode(object.getJsonArray(Spec.REQUIRED_ATTRIBUTES, null));
        List<AttributeType> optionalAttributes = AttributeTypeCodec.decode(object.getJsonArray(Spec.OPTIONAL_ATTRIBUTES, null));
        return new ClusterDefinition(type, requiredAttributes, optionalAttributes);
    }

    public static JsonObject encode(ClusterDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.REQUIRED_ATTRIBUTES, AttributeTypeCodec.encode(def.requiredAttributes()));
        o.put(Spec.OPTIONAL_ATTRIBUTES, AttributeTypeCodec.encode(def.optionalAttributes()));

//        if (def.requiredAttributes().size() > 0) {
//            o.put(Spec.REQUIRED_ATTRIBUTES, AttributeTypeCodec.encode(def.requiredAttributes()));
//        }
//
//        if (def.optionalAttributes().size() > 0) {
//            o.put(Spec.OPTIONAL_ATTRIBUTES, AttributeTypeCodec.encode(def.optionalAttributes()));
//        }

        return o;
    }
}
