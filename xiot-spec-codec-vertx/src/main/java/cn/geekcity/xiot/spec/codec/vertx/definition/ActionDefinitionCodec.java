package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ActionDefinition;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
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

    public static ActionDefinition decode(JsonObject object) {
        ActionType type = ActionType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<ArgumentDefinition> in = ArgumentDefinitionCodec.decode(object.getJsonArray(Spec.IN, null));
        List<ArgumentDefinition> out = ArgumentDefinitionCodec.decode(object.getJsonArray(Spec.OUT, null));
        return new ActionDefinition(type, description, in, out);
    }

    public static List<JsonObject> encode(List<ActionDefinition> list) {
        return list.stream().map(ActionDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static JsonObject encode(ActionDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.in().size() > 0) {
            o.put(Spec.IN, ArgumentDefinitionCodec.encode(def.in()));
        }

        if (def.out().size() > 0) {
            o.put(Spec.OUT, ArgumentDefinitionCodec.encode(def.out()));
        }

        return o;
    }
}