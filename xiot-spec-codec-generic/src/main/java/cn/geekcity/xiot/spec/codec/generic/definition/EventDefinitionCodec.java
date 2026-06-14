package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.EventDefinition;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

public final class EventDefinitionCodec {

    private EventDefinitionCodec() {
    }

    public static EventDefinition decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString(Spec.LIFECYCLE, ""));
        EventType type = EventType.parse(o.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<ArgumentDefinition> arguments = ArgumentDefinitionCodec.decodeArray(o.optJSONArray(Spec.ARGUMENTS));
        EventDefinition def = new EventDefinition(type, description, arguments);
        def.lifecycle(lifecycle);
        return def;
    }

    public static JSONObject encode(EventDefinition def) throws JSONException {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (!def.arguments().isEmpty()) {
            o.put(Spec.ARGUMENTS, ArgumentDefinitionCodec.encodeArray(def.arguments()));
        }

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }
}