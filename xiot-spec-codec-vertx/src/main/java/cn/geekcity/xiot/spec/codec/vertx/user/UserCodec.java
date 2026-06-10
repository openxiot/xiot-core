package cn.geekcity.xiot.spec.codec.vertx.user;

import cn.geekcity.xiot.spec.user.User;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Deprecated
public class UserCodec {

    public static User decode(JsonObject o) {
        String id = o.getString("id", "");
        String role = o.getString("role", "");
        long notBefore = o.getLong("notBefore", 0L);
        long notAfter = o.getLong("notAfter", 0L);
        int index = o.getInteger("index", 0);
        String homeId = o.getString("homeId", null);
        String spaceId = o.getString("spaceId", null);

        User user = new User(id, homeId, spaceId, role).index(index);

        if (notAfter != 0) {
            user.notAfter(notAfter);
        }

        if (notBefore != 0) {
            user.notBefore(notBefore);
        }

        return user;
    }

    public static JsonObject encode(User x) {
        return  new JsonObject()
                .put("id", x.id())
                .put("role", x.role())
                .put("notBefore", x.notBeforeTime())
                .put("notAfter", x.notAfterTime())
                .put("index", x.index())
                .put("spaceId", x.spaceId())
                .put("homeId", x.homeId())
                ;
    }
    
    public static JsonArray encode(Collection<User> users) {
        JsonArray array = new JsonArray();

        if (users != null) {
            for (User x : users) {
                array.add(encode(x));
            }
        }

        return array;
    }

    public static List<User> decode(JsonArray array) {
        List<User> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                list.add(decode(array.getJsonObject(i)));
            }
        }

        return list;
    }
}
