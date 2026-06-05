package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.NamespaceDefinition;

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
        String namespace = FastJsonUtil.getStringWithDefault(object, Spec.NAMESPACE, "");
        if (namespace.length() == 0) {
            throw new IllegalArgumentException("namespace is empty");
        }

        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        return new NamespaceDefinition(namespace, description);
    }

    public static JSONObject encode(NamespaceDefinition def) {
        JSONObject o = new JSONObject();
        o.put(Spec.NAMESPACE, def.namespace());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        return o;
    }
}