package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.CategoryDefinition;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class CategoryDefinitionCodec {

    private CategoryDefinitionCodec() {
    }

    public static List<CategoryDefinition> decode(List<JsonObject> array) {
        return array.stream().map(CategoryDefinitionCodec::decode).collect(Collectors.toList());
    }

    public static List<JsonObject> encode(List<CategoryDefinition> list) {
        return list.stream().map(CategoryDefinitionCodec::encode).collect(Collectors.toList());
    }

    public static CategoryDefinition decode(JsonObject object) {
        String name = object.getString(Spec.NAME, "");
        if (name.length() == 0) {
            throw new IllegalArgumentException("Category is empty");
        }

        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        return new CategoryDefinition(name, description);
    }

    public static JsonObject encode(CategoryDefinition def) {
        JsonObject o = new JsonObject();
        o.put(Spec.NAME, def.name());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        return o;
    }
}