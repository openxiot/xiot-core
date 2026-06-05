package cn.geekcity.xiot.spec.codec.generic.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.generic.definition.PropertyDefinitionCodec;
import cn.geekcity.xiot.spec.definition.PropertyDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class PropertyDefinitionWithLifecycleCodec {

    private PropertyDefinitionWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<PropertyDefinition<?>> object) {
        return new JSONObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", PropertyDefinitionCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<PropertyDefinition<?>>> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<PropertyDefinition<?>> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<PropertyDefinition<?>> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString("lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        PropertyDefinition<?> p = PropertyDefinitionCodec.decode(definition);
        return new ObjectWithLifecycle<PropertyDefinition<?>>(lifecycle, p);
    }

    public static List<ObjectWithLifecycle<PropertyDefinition<?>>> decode(JSONArray array) {
        List<ObjectWithLifecycle<PropertyDefinition<?>>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    ObjectWithLifecycle<PropertyDefinition<?>> p = decode((JSONObject)o);
                    list.add(p);
                }
            }
        }

        return list;
    }
}
