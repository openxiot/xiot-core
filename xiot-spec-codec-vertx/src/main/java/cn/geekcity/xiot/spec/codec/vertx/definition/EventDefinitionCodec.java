package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.EventDefinition;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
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

    public static EventDefinition decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString(Spec.LIFECYCLE, ""));
        EventType type = EventType.parse(o.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));
        List<ArgumentDefinition> arguments = ArgumentDefinitionCodec.decode(o.getJsonArray(Spec.ARGUMENTS, null));
        EventDefinition def = new EventDefinition(type, description, arguments);
        def.lifecycle(lifecycle);
        return def;
    }

    public static JsonObject encode(EventDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (!def.arguments().isEmpty()) {
            o.put(Spec.ARGUMENTS, ArgumentDefinitionCodec.encode(def.arguments()));
        }

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }
}