package cn.geekcity.xiot.spec.codec.vertx.space;

import cn.geekcity.xiot.spec.space.Space;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

@Deprecated
public class SpaceCodec {

    public static Space decode(JsonObject o) {
        String id = o.getString("id", "");
        String name = o.getString("name", "");
        String rootId = o.getString("rootId", null);
        String parentId = o.getString("parentId", null);
        int index = o.getInteger("index", 0);

        return new Space(id,
                name,
                rootId,
                parentId,
                index
        );
    }

    public static JsonObject encode(Space x) {
        JsonObject o =  new JsonObject()
                .put("id", x.id())
                .put("name", x.name())
                .put("index", x.index())
                ;

        if (x.rootId() != null) {
            o.put("rootId", x.rootId());
        }

        if (x.parentId() != null) {
            o.put("parentId", x.parentId());
        }

        return o;
    }
    
    public static JsonArray encode(List<Space> rules) {
        JsonArray jsonArray = new JsonArray();

        if (rules != null) {
            for (Space x : rules) {
                jsonArray.add(encode(x));
            }
        }

        return jsonArray;
    }

    public static List<Space> decode(JsonArray array) {
        List<Space> spaces = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                spaces.add(decode(array.getJsonObject(i)));
            }
        }

        return spaces;
    }
}
