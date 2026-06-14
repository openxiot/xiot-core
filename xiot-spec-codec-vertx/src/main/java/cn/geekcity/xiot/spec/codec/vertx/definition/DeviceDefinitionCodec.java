package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.DeviceDefinition;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class DeviceDefinitionCodec {

    private DeviceDefinitionCodec() {
    }

    public static List<DeviceDefinition> decode(List<JsonObject> array) {
        return array.stream().map(DeviceDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static List<JsonObject> encode(List<DeviceDefinition> list) {
        return list.stream().map(DeviceDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static DeviceDefinition decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString(Spec.LIFECYCLE, ""));
        String category = o.getString(Spec.CATEGORY, null);
        DeviceType type = DeviceType.parse(o.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));

        DeviceDefinition def = new DeviceDefinition(category, type, description);
        def.lifecycle(lifecycle);
        return def;
    }

    public static JsonObject encode(DeviceDefinition def) {
        JsonObject o = new JsonObject();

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