package cn.geekcity.xiot.spec.codec.vertx.rbac.organization;

import cn.geekcity.xiot.spec.rbac.organization.Organization;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OrganizationCodec {

    private OrganizationCodec() {
    }

    public static Organization decode(JsonObject o) {
        String id = o.getString("id", "");
        String description = o.getString("description", "");
        List<Integer> roles = o.getJsonArray("roles", new JsonArray())
                .stream()
                .filter(x -> x instanceof Integer)
                .map(x -> (Integer) x)
                .collect(Collectors.toList());

        return new Organization(id, description, roles);
    }

    public static JsonObject encode(Organization x) {
        return new JsonObject()
                .put("id", x.id())
                .put("description", x.description())
                .put("roles", x.roles());
    }

    public static List<Organization> decode(JsonArray array) {
        List<Organization> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<Organization> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (Organization o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }
}
