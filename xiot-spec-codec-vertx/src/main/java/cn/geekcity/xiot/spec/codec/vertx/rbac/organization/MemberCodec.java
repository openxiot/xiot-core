package cn.geekcity.xiot.spec.codec.vertx.rbac.organization;

import cn.geekcity.xiot.spec.rbac.organization.Member;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class MemberCodec {

    private MemberCodec() {
    }

    public static Member decode(JsonObject o) {
        String organizationId = o.getString("organizationId", "");
        int accountId = o.getInteger("accountId", 0);
        String status = o.getString("status", "");
        int role = o.getInteger("role", 0);

        return new Member(organizationId, accountId, status, role);
    }

    public static JsonObject encode(Member x) {
        return new JsonObject()
                .put("accountId", x.accountId())
                .put("organizationId", x.organizationId())
                .put("status", x.status().toString())
                .put("role", x.role());
    }

    public static List<Member> decode(JsonArray array) {
        List<Member> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<Member> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (Member o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }
}
