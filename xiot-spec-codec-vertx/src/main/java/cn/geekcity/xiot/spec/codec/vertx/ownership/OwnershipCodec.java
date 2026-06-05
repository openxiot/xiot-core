package cn.geekcity.xiot.spec.codec.vertx.ownership;

import cn.geekcity.xiot.spec.ownership.Ownership;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class OwnershipCodec {

    private OwnershipCodec() {
    }

    public static List<Ownership> decode(JsonArray array) {
        List<Ownership> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<Ownership> ownerships) {
        return new JsonArray(ownerships.stream().map(OwnershipCodec::encode).collect(Collectors.toList()));
    }

    public static Ownership decode(JsonObject o) {
        Ownership ownership = new Ownership(
                o.getString("appId"),
                o.getString("ownerId"),
                o.getString("did"),
                o.getString("token"),
                o.getString("rootId", null),
                o.getString("cloudId", null)
        );

        if (o.containsKey("createAt")) {
            ownership.createAt(o.getLong("createAt", null));
        }

        if (o.containsKey("updateAt")) {
            ownership.updateAt(o.getLong("updateAt", null));
        }

        return ownership;
    }

    public static JsonObject encode(Ownership o) {
        JsonObject object = new JsonObject()
                .put("appId", o.appId())
                .put("ownerId", o.ownerId())
                .put("did", o.did())
                .put("token", o.token());

        if (o.rootId() != null) {
            object.put("rootId", o.rootId());
        }

        if (o.cloudId() != null) {
            object.put("cloudId", o.cloudId());
        }

        if (o.createAt() != null) {
            object.put("createAt", o.createAtTime());
        }

        if (o.updateAt() != null) {
            object.put("updateAt", o.updateAtTime());
        }

        return object;
    }
}
