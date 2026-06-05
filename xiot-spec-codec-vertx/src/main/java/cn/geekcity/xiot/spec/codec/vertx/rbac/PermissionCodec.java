package cn.geekcity.xiot.spec.codec.vertx.rbac;

import cn.geekcity.xiot.spec.rbac.Permission;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class PermissionCodec {

    private PermissionCodec() {
    }

    public static Permission decode(JsonObject o) {
        return new Permission(
                o.getInteger("id", 0),
                o.getInteger("parent_id", 0),
                o.getString("text", ""),
                o.getString("code", ""),
                o.getString("remark", "")
        );
    }

    public static JsonObject encode(Permission x) {
        return new JsonObject()
                .put("id", x.id())
                .put("parent_id", x.parentId())
                .put("text", x.text())
                .put("code", x.code())
                .put("remark", x.remark());
    }

    public static List<Permission> decode(JsonArray array) {
        List<Permission> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<Permission> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (Permission o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }
}
