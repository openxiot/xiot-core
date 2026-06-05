package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.EventDefinition;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class EventDefinitionCodec {

    private EventDefinitionCodec() {
    }

    public static List<EventDefinition> decode(List<JsonObject> array) {
        return array.stream().map(EventDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static List<JsonObject> encode(List<EventDefinition> list) {
        return list.stream().map(EventDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static EventDefinition decode(JsonObject object) {
        EventType type = EventType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<ArgumentDefinition> arguments = ArgumentDefinitionCodec.decode(object.getJsonArray(Spec.ARGUMENTS, null));
        return new EventDefinition(type, description, arguments);
    }

    public static JsonObject encode(EventDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.arguments().size() > 0) {
            o.put(Spec.ARGUMENTS, ArgumentDefinitionCodec.encode(def.arguments()));
        }

        return o;
    }
}