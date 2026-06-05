package cn.geekcity.xiot.spec.codec.fastjson.lifecycle.definition;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.definition.UnitDefinitionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.definition.UnitDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;

import java.util.ArrayList;
import java.util.List;

public class UnitDefinitionWithLifecycleCodec {

    private UnitDefinitionWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<UnitDefinition> object) {
        return new JSONObject()
                .fluentPut("lifecycle", object.lifecycle().toString())
                .fluentPut("definition", UnitDefinitionCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<UnitDefinition>> list) {
        JSONArray array = new JSONArray();

        if (list != null) {
            for (ObjectWithLifecycle<UnitDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<UnitDefinition> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(FastJsonUtil.getStringWithDefault(o, "lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, UnitDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<UnitDefinition>> decode(JSONArray array) {
        List<ObjectWithLifecycle<UnitDefinition>> list = new ArrayList<>();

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
