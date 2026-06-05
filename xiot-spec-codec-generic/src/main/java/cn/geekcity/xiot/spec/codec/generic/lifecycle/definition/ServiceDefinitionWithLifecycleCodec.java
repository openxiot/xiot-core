package cn.geekcity.xiot.spec.codec.generic.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.generic.definition.ServiceDefinitionCodec;
import cn.geekcity.xiot.spec.definition.ServiceDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ServiceDefinitionWithLifecycleCodec {

    private ServiceDefinitionWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<ServiceDefinition> object) {
        return new JSONObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", ServiceDefinitionCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<ServiceDefinition>> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<ServiceDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<ServiceDefinition> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString("lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, ServiceDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<ServiceDefinition>> decode(JSONArray array) {
        List<ObjectWithLifecycle<ServiceDefinition>> list = new ArrayList<>();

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
