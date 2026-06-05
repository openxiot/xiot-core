package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.UnitDefinition;
import cn.geekcity.xiot.spec.definition.urn.UnitType;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class UnitDefinitionCodec {

    private UnitDefinitionCodec() {
    }

    public static List<UnitDefinition> decode(List<JsonObject> array) {
        return array.stream().map(UnitDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static List<JsonObject> encode(List<UnitDefinition> list) {
        return list.stream().map(UnitDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static UnitDefinition decode(JsonObject object) {
        UnitType type = UnitType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        return new UnitDefinition(type, description);
    }

    public static JsonObject encode(UnitDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        return o;
    }
}