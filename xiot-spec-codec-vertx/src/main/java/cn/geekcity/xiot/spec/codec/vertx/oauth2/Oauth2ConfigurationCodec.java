package cn.geekcity.xiot.spec.codec.vertx.oauth2;

import cn.geekcity.xiot.spec.oauth2.Oauth2Configuration;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public final class Oauth2ConfigurationCodec {

    private Oauth2ConfigurationCodec() {
    }

    public static List<Oauth2Configuration> decode(JsonArray oauth2) {
        List<Oauth2Configuration> configurations = new ArrayList<>();

        oauth2.forEach(x -> {
            if (x instanceof JsonObject) {
                JsonObject o = (JsonObject) x;
                configurations.add(Oauth2ConfigurationCodec.decode(o));
            }
        });

        return configurations;
    }

    public static Oauth2Configuration decode(JsonObject o) {
        return new Oauth2Configuration(
                o.getString("platformId"),
                o.getString("platformName"),
                o.getString("clientId"),
                o.getString("clientSecret"),
                o.getString("callbackUrl"),
                o.getString("accessTokenUrl"),
                o.getString("profileUrl"),
                o.getString("redirectUrl"),
                o.getString("authorizeUrl"),
                o.getString("icon"),
                o.getBoolean("available", true)
        );
    }

    public static JsonArray encode(Collection<Oauth2Configuration> values) {
        List<JsonObject> array = values.stream()
                .map(Oauth2ConfigurationCodec::encode)
                .collect(Collectors.toList());
        return new JsonArray(array);
    }

    public static JsonObject encode(Oauth2Configuration o) {
        return new JsonObject()
                .put("platformId", o.platformId())
                .put("platformName", o.platformName())
                .put("clientId", o.clientId())
                .put("clientSecret", o.clientSecret())
                .put("callbackUrl", o.callbackUrl())
                .put("accessTokenUrl", o.accessTokenUrl())
                .put("profileUrl", o.profileUrl())
                .put("redirectUrl", o.redirectUrl())
                .put("authorizeUrl", o.authorizeUrl())
                .put("icon", o.icon())
                .put("available", o.available());
    }
}
