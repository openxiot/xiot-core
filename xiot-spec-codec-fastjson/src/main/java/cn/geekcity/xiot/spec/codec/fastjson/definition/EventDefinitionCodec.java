package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.EventDefinition;
import cn.geekcity.xiot.spec.definition.urn.EventType;

import java.util.List;
import java.util.Map;

public final class EventDefinitionCodec {

    private EventDefinitionCodec() {
    }

    public static EventDefinition decode(JSONObject object) {
        EventType type = EventType.parse(FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<ArgumentDefinition> arguments = ArgumentDefinitionCodec.decodeArray(object.getJSONArray(Spec.ARGUMENTS));
        return new EventDefinition(type, description, arguments);
    }

    public static JSONObject encode(EventDefinition def) throws JSONException {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.arguments().size() > 0) {
            o.put(Spec.ARGUMENTS, ArgumentDefinitionCodec.encodeArray(def.arguments()));
        }

        return o;
    }
}