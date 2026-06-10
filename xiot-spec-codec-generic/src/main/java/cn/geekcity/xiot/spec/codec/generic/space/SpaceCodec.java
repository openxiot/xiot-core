package cn.geekcity.xiot.spec.codec.generic.space;

import cn.geekcity.xiot.spec.space.Space;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

@Deprecated
public class SpaceCodec {

    public static Space decode(JSONObject o) {
        String id = o.optString("id", "");
        String name = o.optString("name", "");
        String rootId = o.optString("rootId", null);
        String parentId = o.optString("parentId", null);
        int index = o.optInt("index", 0);

        return new Space(id,
                name,
                rootId,
                parentId,
                index
        );
    }
    
    public static JSONObject encode(Space x) {
        JSONObject o =  new JSONObject()
                .put("id", x.id())
                .put("name", x.name())
                .put("index", x.index());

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
                jsonArray.put(encode(x));
            }
        }

        return jsonArray;
    }

    public static List<Space> decode(JSONArray array) {
        List<Space> rules = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                rules.add(decode(array.getJSONObject(i)));
            }
        }

        return rules;
    }
}
