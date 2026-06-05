package cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.devices;

import cn.geekcity.xiot.spec.codec.fastjson.space.SpaceDeviceCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.space.devices.OwnerSpaceDeviceRemoved;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerSpaceDeviceRemovedCodec {

    private OwnerSpaceDeviceRemovedCodec() {
    }

    public static JSONObject encode(OwnerSpaceDeviceRemoved x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        if (x.userId() != null) {
            o.put("userId", x.userId());
        }

        o.put("devices", SpaceDeviceCodec.encode(x.devices()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerSpaceDeviceRemoved decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        JSONArray devices = FastJsonUtil.getArrayWithDefault(o, "devices", new JSONArray());
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());

        OwnerSpaceDeviceRemoved x = new OwnerSpaceDeviceRemoved(timestamp, appId, ownerId, userId, SpaceDeviceCodec.decode(devices));
        x.status(FastJsonUtil.getIntWithDefault(o, "status", 0));
        x.description(FastJsonUtil.getStringWithDefault(o, "description", null));
        return x;
    }
}
