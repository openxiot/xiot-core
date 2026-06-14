package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.DeviceDefinition;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

/**
 * @author ouyang
 */
public final class DeviceDefinitionCodec {

    private DeviceDefinitionCodec() {
    }

    public static DeviceDefinition decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString(Spec.LIFECYCLE, ""));
        String category = o.optString(Spec.CATEGORY, null);
        DeviceType type = DeviceType.parse(o.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        DeviceDefinition def = new DeviceDefinition(category, type, description);
        def.lifecycle(lifecycle);
        return def;
    }

    public static JSONObject encode(DeviceDefinition def) throws JSONException {
        JSONObject o = new JSONObject();

        if (def.category() != null) {
            o.put(Spec.CATEGORY, def.category());
        }

        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, def.lifecycle().toString());
        }

        return o;
    }
}