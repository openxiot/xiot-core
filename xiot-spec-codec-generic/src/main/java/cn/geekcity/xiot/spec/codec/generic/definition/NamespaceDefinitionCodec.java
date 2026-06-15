package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.NamespaceDefinition;
import cn.geekcity.xiot.spec.visibility.Visibility;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class NamespaceDefinitionCodec {

    private NamespaceDefinitionCodec() {
    }

    public static List<NamespaceDefinition> decode(List<JSONObject> array) {
        List<NamespaceDefinition> list = new ArrayList<>();

        for (JSONObject o : array) {
            list.add(NamespaceDefinitionCodec.decode(o));
        }

        return list;
    }

    public static List<JSONObject> encode(List<NamespaceDefinition> definitions) {
        List<JSONObject> list = new ArrayList<>();

        for (NamespaceDefinition definition : definitions) {
            list.add(NamespaceDefinitionCodec.encode(definition));
        }

        return list;
    }

    public static NamespaceDefinition decode(JSONObject object) {
        String organization = object.optString(Spec.ORGANIZATION, "");
        String visibility = object.optString(Spec.VISIBILITY, "");

        String namespace = object.optString(Spec.NAMESPACE, "");
        if (namespace.isEmpty()) {
            throw new IllegalArgumentException("namespace is empty");
        }

        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        NamespaceDefinition def = new NamespaceDefinition(namespace, description);
        def.visibility(visibility);
        def.organization(organization);

        return def;
    }

    public static JSONObject encode(NamespaceDefinition def) {
        JSONObject o = new JSONObject();
        o.put(Spec.NAMESPACE, def.namespace());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));

        if (def.organization() != null) {
            o.put(Spec.ORGANIZATION, def.organization());
        }

        if (def.visibility() != null) {
            if (def.visibility() != Visibility.UNDEFINED) {
                o.put(Spec.VISIBILITY, def.visibility().toString());
            }
        }

        return o;
    }
}