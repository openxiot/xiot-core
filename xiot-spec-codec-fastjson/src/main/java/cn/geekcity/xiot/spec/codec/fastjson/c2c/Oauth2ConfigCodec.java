package cn.geekcity.xiot.spec.codec.fastjson.c2c;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.c2c.Oauth2Config;

import java.util.ArrayList;
import java.util.List;

public class Oauth2ConfigCodec {
    private Oauth2ConfigCodec() {
    }

    public static Oauth2Config decode(JSONObject obj) {
        if (obj == null) return null;

        String clientId = obj.getString("clientId");
        String clientSecret = obj.getString("clientSecret");
        String authorizeUrl = obj.getString("authorizeUrl");
        String callbackUrl = obj.getString("callbackUrl");
        String accessTokenUrl = obj.getString("accessTokenUrl");
        String refreshTokenUrl = obj.getString("refreshTokenUrl");
        String grantType = obj.getString("grantType");
        String scope = obj.getString("scope");
        String state = obj.getString("state");

        return new Oauth2Config()
                .clientId(clientId)
                .clientSecret(clientSecret)
                .authorizeUrl(authorizeUrl)
                .callbackUrl(callbackUrl)
                .accessTokenUrl(accessTokenUrl)
                .refreshTokenUrl(refreshTokenUrl)
                .grantType(grantType)
                .scope(scope)
                .state(state)
                ;
    }

    public static JSONObject encode(Oauth2Config item) {
        if (item == null) return null;

        JSONObject obj = new JSONObject();
        if (item.clientId() != null) {
            obj.put("clientId", item.clientId());
        }
        if (item.clientSecret() != null) {
            obj.put("clientSecret", item.clientSecret());
        }
        if (item.authorizeUrl() != null) {
            obj.put("authorizeUrl", item.authorizeUrl());
        }
        if (item.callbackUrl() != null) {
            obj.put("callbackUrl", item.callbackUrl());
        }
        if (item.accessTokenUrl() != null) {
            obj.put("accessTokenUrl", item.accessTokenUrl());
        }
        if (item.refreshTokenUrl() != null) {
            obj.put("refreshTokenUrl", item.refreshTokenUrl());
        }
        if (item.grantType() != null) {
            obj.put("grantType", item.grantType());
        }
        if (item.scope() != null) {
            obj.put("scope", item.scope());
        }
        if (item.state() != null) {
            obj.put("state", item.state());
        }
        return obj;
    }


    public static List<Oauth2Config> decode(JSONArray array) {
        List<Oauth2Config> items = new ArrayList<>();

        if (array == null) {
            return items;
        }

        for (Object o : array) {
            if (o instanceof JSONObject) {
                items.add(decode((JSONObject) o));
            }
        }

        return items;
    }

    public static JSONArray encode(List<Oauth2Config> items) {
        List<Object> array = new ArrayList<>(items.size());
        for (Oauth2Config item : items) {
            array.add(Oauth2ConfigCodec.encode(item));
        }
        return new JSONArray(array);
    }
}
