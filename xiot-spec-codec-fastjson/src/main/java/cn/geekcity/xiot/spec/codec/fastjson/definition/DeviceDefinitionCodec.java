package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.DeviceDefinition;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;

import java.util.Map;

/**
 * @author ouyang
 */
public final class DeviceDefinitionCodec {

    private DeviceDefinitionCodec() {
    }

    public static DeviceDefinition decode(JSONObject object) {
        String category = FastJsonUtil.getStringWithDefault(object, Spec.CATEGORY, null);
        DeviceType type = DeviceType.parse(FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        return new DeviceDefinition(category, type, description);
    }

    public static JSONObject encode(DeviceDefinition def) throws JSONException {
        JSONObject o = new JSONObject();

        if (def.category() != null) {
            o.put(Spec.CATEGORY, def.category());
        }

        o.put(Spec.TYPE, def.type().toString());
        o.put(Spec.DESCRIPTION, DescriptionCodec.encode(def.description()));
        return o;
    }
}