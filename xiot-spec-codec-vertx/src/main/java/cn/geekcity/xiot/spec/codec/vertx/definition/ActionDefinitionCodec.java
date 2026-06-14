package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ActionDefinition;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ActionDefinitionCodec {

    private ActionDefinitionCodec() {
    }

    public static List<ActionDefinition> decode(List<JsonObject> array) {
        return array.stream().map(ActionDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static ActionDefinition decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString(Spec.LIFECYCLE, ""));
        ActionType type = ActionType.parse(o.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));
        List<ArgumentDefinition> in = ArgumentDefinitionCodec.decode(o.getJsonArray(Spec.IN, null));
        List<ArgumentDefinition> out = ArgumentDefinitionCodec.decode(o.getJsonArray(Spec.OUT, null));

        ActionDefinition def = new ActionDefinition(type, description, in, out);
        def.lifecycle(lifecycle);
        return def;
    }

    public static List<JsonObject> encode(List<ActionDefinition> list) {
        return list.stream().map(ActionDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static JsonObject encode(ActionDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (!def.in().isEmpty()) {
            o.put(Spec.IN, ArgumentDefinitionCodec.encode(def.in()));
        }

        if (!def.out().isEmpty()) {
            o.put(Spec.OUT, ArgumentDefinitionCodec.encode(def.out()));
        }

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }
}