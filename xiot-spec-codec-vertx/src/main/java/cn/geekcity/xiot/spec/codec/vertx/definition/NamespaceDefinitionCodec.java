package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.NamespaceDefinition;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class NamespaceDefinitionCodec {

    private NamespaceDefinitionCodec() {
    }

    public static List<NamespaceDefinition> decode(List<JsonObject> array) {
        return array.stream().map(NamespaceDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static List<JsonObject> encode(List<NamespaceDefinition> list) {
        return list.stream().map(NamespaceDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static NamespaceDefinition decode(JsonObject object) {
        String organization = object.getString(Spec.ORGANIZATION, "");

        String namespace = object.getString(Spec.NAMESPACE, "");
        if (namespace.isEmpty()) {
            throw new IllegalArgumentException("namespace is empty");
        }

        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        return new NamespaceDefinition(organization, namespace, description);
    }

    public static JsonObject encode(NamespaceDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.NAMESPACE, def.namespace());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        return o;
    }
}