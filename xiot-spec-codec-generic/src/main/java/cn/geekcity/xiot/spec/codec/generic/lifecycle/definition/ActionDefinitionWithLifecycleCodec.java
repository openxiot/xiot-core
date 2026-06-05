package cn.geekcity.xiot.spec.codec.generic.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.generic.definition.ActionDefinitionCodec;
import cn.geekcity.xiot.spec.definition.ActionDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class ActionDefinitionWithLifecycleCodec {

    private ActionDefinitionWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<ActionDefinition> object) {
        return new JSONObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", ActionDefinitionCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<ActionDefinition>> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<ActionDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<ActionDefinition> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString("lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, ActionDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<ActionDefinition>> decode(JSONArray array) {
        List<ObjectWithLifecycle<ActionDefinition>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject)o));
                }
            }
        }

        return list;
    }
}
