package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.FormatDefinition;
import cn.geekcity.xiot.spec.definition.urn.FormatType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import org.json.JSONObject;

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

    public static FormatDefinition decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString(Spec.LIFECYCLE, ""));
        FormatType type = FormatType.parse(o.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        FormatDefinition def = new FormatDefinition(type, description);
        def.lifecycle(lifecycle);
        return def;
    }

    public static JSONObject encode(FormatDefinition def) {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }
}