package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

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
        } else if (object instanceof JSONObject) {
            JSONObject o = (JSONObject) object;
            for (String key : o.keySet()) {
                String value = o.optString(key, null);
                if (value != null) {
                    description.put(key, value);
                }
            }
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

        return new JSONObject(description);
    }
}