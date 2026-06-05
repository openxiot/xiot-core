package cn.geekcity.xiot.spec.codec.generic.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.generic.definition.EventDefinitionCodec;
import cn.geekcity.xiot.spec.definition.EventDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class EventDefinitionWithLifecycleCodec {

    private EventDefinitionWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<EventDefinition> object) {
        return new JSONObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", EventDefinitionCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<EventDefinition>> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<EventDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<EventDefinition> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString("lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, EventDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<EventDefinition>> decode(JSONArray array) {
        List<ObjectWithLifecycle<EventDefinition>> list = new ArrayList<>();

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
