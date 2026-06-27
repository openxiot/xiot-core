package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import io.vertx.core.json.JsonObject;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ouyang
 */
public final class DescriptionCodec {

    private DescriptionCodec() {
    }

    public static Map<String, String> decode(Object object) {
        Map<String, String> description = new HashMap<>();

        if (object instanceof String) {
            description.put(Spec.DESCRIPTION_EN_US, (String)object);
        } else if (object instanceof JsonObject) {
            JsonObject o = (JsonObject) object;
            o.forEach(x -> {
                if (x.getValue() instanceof String) {
                    description.put(x.getKey(), (String) x.getValue());
                }
            });
        }

        return description;
    }

    public static Object encode(Map<String, String> description) {
        if (description.size() == 1) {
            String enValue = description.get(Spec.DESCRIPTION_EN_US);
            if (enValue != null) {
                return enValue;
            }
        }

        JsonObject o = new JsonObject();
        description.forEach(o::put);
        return o;
    }
}