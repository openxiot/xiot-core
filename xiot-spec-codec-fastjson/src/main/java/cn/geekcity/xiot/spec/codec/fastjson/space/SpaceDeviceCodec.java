package cn.geekcity.xiot.spec.codec.fastjson.space;

import cn.geekcity.xiot.spec.codec.fastjson.space.element.device.DeviceInSpaceCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.space.SpaceDevice;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SpaceDeviceCodec {

    public static SpaceDevice decode(JSONObject o) {
        String spaceId = FastJsonUtil.getStringWithDefault(o,"spaceId", "");
        String spaceRootId = FastJsonUtil.getStringWithDefault(o,"spaceRootId", "");
        String id = FastJsonUtil.getStringWithDefault(o,"id", "");
        int index = FastJsonUtil.getIntWithDefault(o,"index", 0);
        return new SpaceDevice(spaceId, spaceRootId, id, index);
    }

    public static JSONObject encode(SpaceDevice x) {
        return DeviceInSpaceCodec.encode(x)
                .fluentPut("spaceId", x.spaceId())
                .fluentPut("spaceRootId", x.spaceRootId());
    }

    public static JSONArray encode(List<SpaceDevice> rules) {
        JSONArray array = new JSONArray();

        if (rules != null) {
            for (SpaceDevice x : rules) {
                array.add(encode(x));
            }
        }

        return array;
    }

    public static List<SpaceDevice> decode(JSONArray array) {
        List<SpaceDevice> users = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                users.add(decode(array.getJSONObject(i)));
            }
        }

        return users;
    }
}
