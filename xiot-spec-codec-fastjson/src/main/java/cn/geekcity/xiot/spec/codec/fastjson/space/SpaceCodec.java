package cn.geekcity.xiot.spec.codec.fastjson.space;

import cn.geekcity.xiot.spec.codec.fastjson.space.element.device.DeviceInSpaceCodec;
import cn.geekcity.xiot.spec.codec.fastjson.space.element.rule.RuleInSpaceCodec;
import cn.geekcity.xiot.spec.codec.fastjson.space.element.user.UserInSpaceCodec;
import cn.geekcity.xiot.spec.space.Space;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SpaceCodec {

    public static Space decode(JSONObject o) {
        String id = o.getString("id");
        String name = o.getString("name");
        String rootId = o.getString("rootId");
        String parentId = o.getString("parentId");
        int index = o.getIntValue("index");
        JSONArray devices = o.getJSONArray("devices");
        JSONArray rules = o.getJSONArray("rules");
        JSONArray users = o.getJSONArray("users");

        return new Space(id,
                name,
                rootId,
                parentId,
                index,
                DeviceInSpaceCodec.decode(devices),
                RuleInSpaceCodec.decode(rules),
                UserInSpaceCodec.decode(users)
        );
    }
    
    public static JSONObject encode(Space x) {
        JSONObject o =  new JSONObject()
                .fluentPut("id", x.id())
                .fluentPut("name", x.name())
                .fluentPut("devices", DeviceInSpaceCodec.encode(x.devices().values()))
                .fluentPut("rules", RuleInSpaceCodec.encode(x.rules().values()))
                .fluentPut("users", UserInSpaceCodec.encode(x.users().values()))
                .fluentPut("index", x.index());

        if (x.rootId() != null) {
            o.put("rootId", x.rootId());
        }

        if (x.parentId() != null) {
            o.put("parentId", x.parentId());
        }

        return o;
    }
    
    public static JSONArray encode(List<Space> rules) {
        JSONArray jsonArray = new JSONArray();

        if (rules != null) {
            for (Space x : rules) {
                jsonArray.add(encode(x));
            }
        }

        return jsonArray;
    }

    public static List<Space> decode(JSONArray array) {
        List<Space> rules = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                rules.add(decode(array.getJSONObject(i)));
            }
        }

        return rules;
    }
}
