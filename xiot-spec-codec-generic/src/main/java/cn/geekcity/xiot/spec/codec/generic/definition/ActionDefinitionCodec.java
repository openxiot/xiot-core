package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ActionDefinition;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ActionDefinitionCodec {

    private ActionDefinitionCodec() {
    }

    public static ActionDefinition decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString(Spec.LIFECYCLE, ""));
        ActionType type = ActionType.parse(o.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<ArgumentDefinition> in = ArgumentDefinitionCodec.decodeArray(o.optJSONArray(Spec.IN));
        List<ArgumentDefinition> out = ArgumentDefinitionCodec.decodeArray(o.optJSONArray(Spec.OUT));
        ActionDefinition def = new ActionDefinition(type, description, in, out);
        def.lifecycle(lifecycle);
        return def;
    }

    public static JSONObject encode(ActionDefinition def) throws JSONException {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (!def.in().isEmpty()) {
            o.put(Spec.IN, ArgumentDefinitionCodec.encodeArray(def.in()));
        }

        if (!def.out().isEmpty()) {
            o.put(Spec.OUT, ArgumentDefinitionCodec.encodeArray(def.out()));
        }

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }
}