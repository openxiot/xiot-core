package cn.geekcity.xiot.spec.codec.fastjson.space;

import cn.geekcity.xiot.spec.codec.fastjson.space.element.user.UserInSpaceCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.space.SpaceUser;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SpaceUserCodec {

    public static SpaceUser decode(JSONObject o) {
        String spaceId = FastJsonUtil.getStringWithDefault(o,"spaceId", "");
        String spaceRootId = FastJsonUtil.getStringWithDefault(o,"spaceRootId", "");
        String id = FastJsonUtil.getStringWithDefault(o,"id", "");
        String role = FastJsonUtil.getStringWithDefault(o,"role", "");
        long notBefore = FastJsonUtil.getLongWithDefault(o,"notBefore", 0L);
        long notAfter = FastJsonUtil.getLongWithDefault(o,"notAfter", 0L);
        int index = FastJsonUtil.getIntWithDefault(o,"index", 0);
        return new SpaceUser(spaceId, spaceRootId, id, role, notBefore, notAfter, index);
    }

    public static JSONObject encode(SpaceUser x) {
        return UserInSpaceCodec.encode(x)
                .fluentPut("spaceId", x.spaceId())
                .fluentPut("spaceRootId", x.spaceRootId());
    }

    public static JSONArray encode(List<SpaceUser> rules) {
        JSONArray array = new JSONArray();

        if (rules != null) {
            for (SpaceUser x : rules) {
                array.add(encode(x));
            }
        }

        return array;
    }

    public static List<SpaceUser> decode(JSONArray array) {
        List<SpaceUser> users = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                users.add(decode(array.getJSONObject(i)));
            }
        }

        return users;
    }
}
