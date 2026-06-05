package cn.geekcity.xiot.spec.codec.fastjson.space.element.rule;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.space.element.rule.RuleInSpace;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class RuleInSpaceCodec {

    public static RuleInSpace decode(JSONObject o) {
        String id = FastJsonUtil.getStringWithDefault(o, "id", "");
        int index = FastJsonUtil.getIntWithDefault(o, "index", 0);
        return new RuleInSpace(id, index);
    }

    public static JSONObject encode(RuleInSpace x) {
        return  new JSONObject()
                .fluentPut("id", x.id())
                .fluentPut("index", x.index())
                ;
    }
    
    public static JSONArray encode(Collection<RuleInSpace> collection) {
        JSONArray array = new JSONArray();

        if (collection != null) {
            List<RuleInSpace> list = new ArrayList<>(collection);
            list.sort(new Comparator<RuleInSpace>() {
                @Override
                public int compare(RuleInSpace a, RuleInSpace b) {
                    return a.index() - b.index();
                }
            });

            for (RuleInSpace x : list) {
                array.add(encode(x));
            }
        }

        return array;
    }

    public static List<RuleInSpace> decode(JSONArray array) {
        List<RuleInSpace> users = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                users.add(decode(array.getJSONObject(i)));
            }
        }

        return users;
    }
}
