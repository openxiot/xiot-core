package cn.geekcity.xiot.spec.codec.vertx.oauth2;

import cn.geekcity.xiot.spec.oauth2.Oauth2ClientConfiguration;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class Oauth2ClientConfigurationCodec {

    private Oauth2ClientConfigurationCodec() {
    }

    public static List<Oauth2ClientConfiguration> decode(JsonArray array) {
        List<Oauth2ClientConfiguration> list = new ArrayList<>();

        array.forEach(x -> {
            if (x instanceof JsonObject) {
                list.add(decode((JsonObject)x));
            }
        });

        return list;
    }

    private static Oauth2ClientConfiguration decode(JsonObject o) {
        return new Oauth2ClientConfiguration(
                o.getString("platformId", ""),
                o.getString("platformName", ""),
                o.getString("clientId", ""),
                o.getString("clientSecret", ""),
                o.getString("callbackUrl", ""),
                o.getString("accessTokenUrl", ""),
                o.getString("profileUrl", "")
        );
    }
}
