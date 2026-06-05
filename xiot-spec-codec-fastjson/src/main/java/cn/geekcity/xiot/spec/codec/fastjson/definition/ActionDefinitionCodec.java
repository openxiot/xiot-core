package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ActionDefinition;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.urn.ActionType;

import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ActionDefinitionCodec {

    private ActionDefinitionCodec() {
    }

    public static ActionDefinition decode(JSONObject object) {
        ActionType type = ActionType.parse(FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<ArgumentDefinition> in = ArgumentDefinitionCodec.decodeArray(object.getJSONArray(Spec.IN));
        List<ArgumentDefinition> out = ArgumentDefinitionCodec.decodeArray(object.getJSONArray(Spec.OUT));
        return new ActionDefinition(type, description, in, out);
    }

    public static JSONObject encode(ActionDefinition def) throws JSONException {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.in().size() > 0) {
            o.put(Spec.IN, ArgumentDefinitionCodec.encodeArray(def.in()));
        }

        if (def.out().size() > 0) {
            o.put(Spec.OUT, ArgumentDefinitionCodec.encodeArray(def.out()));
        }

        return o;
    }
}