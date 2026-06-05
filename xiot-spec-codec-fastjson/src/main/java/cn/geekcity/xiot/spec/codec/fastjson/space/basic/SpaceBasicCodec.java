package cn.geekcity.xiot.spec.codec.fastjson.space.basic;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.space.basic.SpaceBasic;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SpaceBasicCodec {

    public static SpaceBasic decode(JSONObject o) {
        String id = FastJsonUtil.getStringWithDefault(o, "id", "");
        String name = FastJsonUtil.getStringWithDefault(o, "name", "");
        String parentId = FastJsonUtil.getStringWithDefault(o, "parentId", null);
        int index = FastJsonUtil.getIntWithDefault(o, "index", 0);
        return new SpaceBasic(id, name, parentId, index);
    }

    public static JSONObject encode(SpaceBasic x) {
        JSONObject o =  new JSONObject()
                .fluentPut("id", x.id())
                .fluentPut("name", x.name())
                .fluentPut("index", x.index())
                ;

        if (x.parentId() != null) {
            o.put("parentId", x.parentId());
        }

        return o;
    }
    
    public static JSONArray encode(List<SpaceBasic> rules) {
        JSONArray array = new JSONArray();

        if (rules != null) {
            for (SpaceBasic x : rules) {
                array.add(encode(x));
            }
        }

        return array;
    }

    public static List<SpaceBasic> decode(JSONArray array) {
        List<SpaceBasic> spaces = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                spaces.add(decode(array.getJSONObject(i)));
            }
        }

        return spaces;
    }
}
