package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.UnitDefinition;
import cn.geekcity.xiot.spec.definition.urn.UnitType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class UnitDefinitionCodec {

    private UnitDefinitionCodec() {
    }

    public static List<UnitDefinition> decode(List<JSONObject> array) {
        List<UnitDefinition> list = new ArrayList<>();

        for (JSONObject o : array) {
            list.add(UnitDefinitionCodec.decode(o));
        }

        return list;
    }

    public static List<JSONObject> encode(List<UnitDefinition> definitions) {
        List<JSONObject> list = new ArrayList<>();

        for (UnitDefinition definition : definitions) {
            list.add(UnitDefinitionCodec.encode(definition));
        }

        return list;
    }

    public static UnitDefinition decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString(Spec.LIFECYCLE, ""));
        UnitType type = UnitType.parse(o.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        UnitDefinition def = new UnitDefinition(type, description);
        def.lifecycle(lifecycle);
        return def;
    }

    public static JSONObject encode(UnitDefinition def) {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }
}