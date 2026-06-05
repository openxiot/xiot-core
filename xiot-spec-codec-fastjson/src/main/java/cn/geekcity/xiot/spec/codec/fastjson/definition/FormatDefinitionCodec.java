package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.FormatDefinition;
import cn.geekcity.xiot.spec.definition.urn.FormatType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class FormatDefinitionCodec {

    private FormatDefinitionCodec() {
    }

    public static List<FormatDefinition> decode(List<JSONObject> array) {
        List<FormatDefinition> list = new ArrayList<>();

        for (JSONObject o : array) {
            list.add(FormatDefinitionCodec.decode(o));
        }

        return list;
    }

    public static List<JSONObject> encode(List<FormatDefinition> definitions) {
        List<JSONObject> list = new ArrayList<>();

        for (FormatDefinition definition : definitions) {
            list.add(FormatDefinitionCodec.encode(definition));
        }

        return list;
    }

    public static FormatDefinition decode(JSONObject object) {
        FormatType type = FormatType.parse(FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        return new FormatDefinition(type, description);
    }

    public static JSONObject encode(FormatDefinition def) {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        return o;
    }
}