package cn.geekcity.xiot.spec.codec.fastjson.notice.owner;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceRemoved;

/**
 * @author ouyang
 */
public final class OwnerDeviceRemovedCodec {

    private OwnerDeviceRemovedCodec() {
    }

    public static JSONObject encode(OwnerDeviceRemoved x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerDeviceRemoved decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        String did = FastJsonUtil.getStringWithDefault(o, "did", "");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new OwnerDeviceRemoved(timestamp, appId, ownerId, userId, did);
    }
}
