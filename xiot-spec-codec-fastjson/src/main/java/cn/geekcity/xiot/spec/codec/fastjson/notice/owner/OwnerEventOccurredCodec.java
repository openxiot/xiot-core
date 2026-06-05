package cn.geekcity.xiot.spec.codec.fastjson.notice.owner;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.operation.EventOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerEventOccurred;

/**
 * @author ouyang
 */
public final class OwnerEventOccurredCodec {

    private OwnerEventOccurredCodec() {
    }

    public static JSONObject encode(OwnerEventOccurred x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("event", EventOperationCodec.QUERY.encode(x.event()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerEventOccurred decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        JSONObject event = o.getJSONObject("event");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
		return new OwnerEventOccurred(timestamp, appId, ownerId, userId, EventOperationCodec.QUERY.decode(event));
    }
}
