package cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space;

import cn.geekcity.xiot.spec.codec.fastjson.space.basic.SpaceIndexableCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.space.OwnerSpacesIndexChanged;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerSpacesIndexChangedCodec {

    private OwnerSpacesIndexChangedCodec() {
    }

    public static JSONObject encode(OwnerSpacesIndexChanged x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("spaces", SpaceIndexableCodec.QUERY.encode(x.spaces()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerSpacesIndexChanged decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        JSONArray spaces = FastJsonUtil.getArrayWithDefault(o, "spaces", new JSONArray());
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new OwnerSpacesIndexChanged(timestamp, appId, ownerId, userId, SpaceIndexableCodec.QUERY.decode(spaces));
    }
}
