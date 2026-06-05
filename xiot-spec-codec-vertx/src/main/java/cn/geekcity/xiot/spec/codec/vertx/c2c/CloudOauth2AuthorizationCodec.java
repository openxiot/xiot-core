package cn.geekcity.xiot.spec.codec.vertx.c2c;

import cn.geekcity.xiot.spec.c2c.CloudOauth2Authorization;
import cn.geekcity.xiot.spec.c2c.Oauth2Authorization;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class CloudOauth2AuthorizationCodec {

    private CloudOauth2AuthorizationCodec() {
    }

    public static CloudOauth2Authorization decode(JsonObject obj) {
        String cloudId = obj.getString("cloudId", "");
        Oauth2Authorization oauth2Authorization = Oauth2AuthorizationCodec.decode(obj.getJsonObject("oauth2Authorization"));
        return new CloudOauth2Authorization()
                .cloudId(cloudId)
                .oauth2Authorization(oauth2Authorization)
                ;
    }

    public static JsonObject encode(CloudOauth2Authorization item) {
        JsonObject obj = new JsonObject();
        obj.put("cloudId", item.cloudId());
        if (item.oauth2Authorization() != null) {
            obj.put("oauth2Authorization", Oauth2AuthorizationCodec.encode(item.oauth2Authorization()));
        }
        return obj;
    }


    public static List<CloudOauth2Authorization> decode(JsonArray array) {
        List<CloudOauth2Authorization> items = new ArrayList<>();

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

    public static JsonArray encode(List<CloudOauth2Authorization> items) {
        List<Object> array = new ArrayList<>(items.size());
        for (CloudOauth2Authorization item : items) {
            array.add(CloudOauth2AuthorizationCodec.encode(item));
        }
        return new JsonArray(array);
    }
}
