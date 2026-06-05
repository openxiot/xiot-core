package cn.geekcity.xiot.spec.codec.fastjson.lifecycle.definition;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.definition.EventDefinitionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.definition.EventDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;

import java.util.ArrayList;
import java.util.List;

public class EventDefinitionWithLifecycleCodec {

    private EventDefinitionWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<EventDefinition> object) {
        return new JSONObject()
                .fluentPut("lifecycle", object.lifecycle().toString())
                .fluentPut("definition", EventDefinitionCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<EventDefinition>> list) {
        JSONArray array = new JSONArray();

        if (list != null) {
            for (ObjectWithLifecycle<EventDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<EventDefinition> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(FastJsonUtil.getStringWithDefault(o, "lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, EventDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<EventDefinition>> decode(JSONArray array) {
        List<ObjectWithLifecycle<EventDefinition>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                list.add(decode(item));
            }
        }

        return list;
    }
}
