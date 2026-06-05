package cn.geekcity.xiot.spec.codec.vertx.rbac;

import cn.geekcity.xiot.spec.rbac.Role;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class RoleCodec {

    private RoleCodec() {
    }

    public static Role decode(JsonObject o) {
        List<Integer> permission = new ArrayList<>();

        JsonArray array = o.getJsonArray("permission", null);
        if (array != null) {
            array.forEach(x -> {
                if (x instanceof Integer) {
                    permission.add((Integer) x);
                }
            });
        }

        return new Role(
                o.getInteger("id", 0),
                o.getInteger("parent_id", 0),
                o.getString("text", ""),
                o.getString("code", ""),
                permission
        );
    }

    public static JsonObject encode(Role x) {
        return new JsonObject()
                .put("id", x.id())
                .put("parent_id", x.parentId())
                .put("text", x.text())
                .put("code", x.code())
                .put("permission", x.permissions());
    }

    public static List<Role> decode(JsonArray array) {
        List<Role> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<Role> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (Role o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }
}
