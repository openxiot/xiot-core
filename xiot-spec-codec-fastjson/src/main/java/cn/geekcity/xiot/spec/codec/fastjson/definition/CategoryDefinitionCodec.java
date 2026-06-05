package cn.geekcity.xiot.spec.codec.fastjson.definition;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.CategoryDefinition;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class CategoryDefinitionCodec {

    private CategoryDefinitionCodec() {
    }

    public static List<CategoryDefinition> decode(List<JSONObject> array) {
        List<CategoryDefinition> list = new ArrayList<>();

        for (JSONObject o : array) {
            list.add(CategoryDefinitionCodec.decode(o));
        }

        return list;
    }

    public static List<JSONObject> encode(List<CategoryDefinition> definitions) {
        List<JSONObject> list = new ArrayList<>();

        for (CategoryDefinition definition : definitions) {
            list.add(CategoryDefinitionCodec.encode(definition));
        }

        return list;
    }

    public static CategoryDefinition decode(JSONObject object) {
        String name = FastJsonUtil.getStringWithDefault(object, Spec.NAME, "");
        if (name.length() == 0) {
            throw new IllegalArgumentException("name is empty");
        }

        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        return new CategoryDefinition(name, description);
    }

    public static JSONObject encode(CategoryDefinition def) {
        JSONObject o = new JSONObject();
        o.put(Spec.NAME, def.name());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        return o;
    }
}