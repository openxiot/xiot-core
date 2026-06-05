package cn.geekcity.xiot.spec.codec.fastjson.template;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.instance.PropertyCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.template.PropertyTemplate;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public final class PropertyTemplateCodec {

    private PropertyTemplateCodec() {
    }

    public static <T>  List<PropertyTemplate<T>> decode(JSONArray array) {
        List<PropertyTemplate<T>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                list.add(decode(item));
            }
        }

        return list;
    }

    public static JSONArray encode(Collection<PropertyTemplate<?>> templates) {
        JSONArray list = new JSONArray();

        for (PropertyTemplate<?> template : templates) {
            list.add(PropertyTemplateCodec.encode(template));
        }

        return new JSONArray(list);
    }

    public static <T> PropertyTemplate<T> decode(JSONObject o) {
        boolean required = FastJsonUtil.getBooleanWithDefault(o, Spec.X_REQUIRED, false);
        return new PropertyTemplate<>(required, PropertyCodec.decode(o));
    }

    public static JSONObject encode(PropertyTemplate<?> template) {
        JSONObject o = PropertyCodec.encode(template);
        o.put(Spec.X_REQUIRED, template.required());
        return o;
    }
}
