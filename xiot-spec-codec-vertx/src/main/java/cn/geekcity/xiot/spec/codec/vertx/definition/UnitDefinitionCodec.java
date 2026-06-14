package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.UnitDefinition;
import cn.geekcity.xiot.spec.definition.urn.UnitType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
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

    public static UnitDefinition decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString(Spec.LIFECYCLE, ""));
        UnitType type = UnitType.parse(o.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));
        UnitDefinition def = new UnitDefinition(type, description);
        def.lifecycle(lifecycle);
        return def;
    }

    public static JsonObject encode(UnitDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }
}