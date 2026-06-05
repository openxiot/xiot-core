package cn.geekcity.xiot.spec.codec.generic.template;

import cn.geekcity.xiot.spec.codec.generic.instance.PropertyCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.template.PropertyTemplate;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public final class PropertyTemplateCodec {

    private PropertyTemplateCodec() {
    }

    public static <T> List<PropertyTemplate<T>> decode(JSONArray array) {
        List<PropertyTemplate<T>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    PropertyTemplate<T> property = decode((JSONObject)o);
                    list.add(property);
                }
            }
        }

        return list;
    }

    public static JSONArray encode(Collection<PropertyTemplate<?>> templates) {
        List<JSONObject> list = new ArrayList<>();

        for (PropertyTemplate<?> template : templates) {
            list.add(PropertyTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static <T> PropertyTemplate<T> decode(JSONObject o) {
        boolean required = o.optBoolean(Spec.X_REQUIRED, false);
        return new PropertyTemplate<>(required, PropertyCodec.<T>decode(o));
    }

    public static JSONObject encode(PropertyTemplate<?> template) {
        JSONObject o = PropertyCodec.encode(template);
        o.put(Spec.X_REQUIRED, template.required());
        return o;
    }
}
