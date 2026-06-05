package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.FormatDefinition;
import cn.geekcity.xiot.spec.definition.urn.FormatType;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class FormatDefinitionCodec {

    private FormatDefinitionCodec() {
    }

    public static List<FormatDefinition> decode(List<JsonObject> array) {
        return array.stream().map(FormatDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static List<JsonObject> encode(List<FormatDefinition> list) {
        return list.stream().map(FormatDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static FormatDefinition decode(JsonObject object) {
        FormatType type = FormatType.parse(object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        return new FormatDefinition(type, description);
    }

    public static JsonObject encode(FormatDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        return o;
    }
}