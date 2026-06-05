package cn.geekcity.xiot.spec.codec.vertx.c2c;

import cn.geekcity.xiot.spec.c2c.Oauth2Authorization;
import cn.geekcity.xiot.spec.c2c.Oauth2AuthorizationState;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class Oauth2AuthorizationCodec {
    private Oauth2AuthorizationCodec() {
    }

    public static Oauth2Authorization decode(JsonObject obj) {
        if (obj == null) return null;

        String userId = obj.getString("userId");
        String userName = obj.getString("userName");
        String state = obj.getString("state");
        return new Oauth2Authorization()
                .userId(userId)
                .userName(userName)
                .state(Oauth2AuthorizationState.fromString(state))
                ;
    }

    public static JsonObject encode(Oauth2Authorization item) {
        if (item == null) return null;

        JsonObject obj = new JsonObject();

        if (item.userId() != null) {
            obj.put("userId", item.userId());
        }
        if (item.userName() != null) {
            obj.put("userName", item.userName());
        }
        if (item.state() != null) {
            obj.put("state", item.state().toString());
        }
        return obj;
    }


    public static List<Oauth2Authorization> decode(JsonArray array) {
        List<Oauth2Authorization> items = new ArrayList<>();

        if (array == null) {
            return items;
        }

        for (Object o : array) {
            if (o instanceof JsonObject) {
                items.add(decode((JsonObject) o));
            }
        }

        return items;
    }

    public static JsonArray encode(List<Oauth2Authorization> items) {
        List<Object> array = new ArrayList<>(items.size());
        for (Oauth2Authorization item : items) {
            array.add(Oauth2AuthorizationCodec.encode(item));
        }
        return new JsonArray(array);
    }
}
