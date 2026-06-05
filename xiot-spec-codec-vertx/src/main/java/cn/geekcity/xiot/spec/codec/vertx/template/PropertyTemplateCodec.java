package cn.geekcity.xiot.spec.codec.vertx.template;

import cn.geekcity.xiot.spec.codec.vertx.instance.PropertyCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.template.PropertyTemplate;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class PropertyTemplateCodec {

    private PropertyTemplateCodec() {
    }

    public static <T> List<PropertyTemplate<T>> decode(JsonArray array) {
        List<PropertyTemplate<T>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject)o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(Collection<PropertyTemplate<?>> templates) {
        return new JsonArray(templates.stream().map(PropertyTemplateCodec::encode).collect(Collectors.toList()));
    }

    public static <T> PropertyTemplate<T> decode(JsonObject o) {
        boolean required = o.getBoolean(Spec.X_REQUIRED, false);
        return new PropertyTemplate<>(required, PropertyCodec.decode(o));
    }

    public static JsonObject encode(PropertyTemplate<?> template) {
        JsonObject o = PropertyCodec.encode(template);
        o.put(Spec.X_REQUIRED, template.required());
        return o;
    }
}
