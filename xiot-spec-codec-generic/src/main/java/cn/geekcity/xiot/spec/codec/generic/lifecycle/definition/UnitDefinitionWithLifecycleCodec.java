package cn.geekcity.xiot.spec.codec.generic.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.generic.definition.UnitDefinitionCodec;
import cn.geekcity.xiot.spec.definition.UnitDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class UnitDefinitionWithLifecycleCodec {

    private UnitDefinitionWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<UnitDefinition> object) {
        return new JSONObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", UnitDefinitionCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<UnitDefinition>> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<UnitDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<UnitDefinition> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString("lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, UnitDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<UnitDefinition>> decode(JSONArray array) {
        List<ObjectWithLifecycle<UnitDefinition>> list = new ArrayList<>();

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
