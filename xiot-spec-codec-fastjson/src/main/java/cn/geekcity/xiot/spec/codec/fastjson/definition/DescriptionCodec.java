package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;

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
        } else if (object instanceof JSONObject || object instanceof Map) {
            JSONObject o = (JSONObject) JSONObject.toJSON(object);
            for (String key : o.keySet()) {
                String value = FastJsonUtil.getStringWithDefault(o, key, null);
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

        return JSON.toJSON(description);
    }
}