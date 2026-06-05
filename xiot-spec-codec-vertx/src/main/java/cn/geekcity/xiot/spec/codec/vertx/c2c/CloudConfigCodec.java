package cn.geekcity.xiot.spec.codec.vertx.c2c;

import cn.geekcity.xiot.spec.c2c.CloudConfig;
import cn.geekcity.xiot.spec.c2c.Oauth2Authorization;
import cn.geekcity.xiot.spec.c2c.Oauth2Config;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class CloudConfigCodec {
    private CloudConfigCodec() {
    }

    public static CloudConfig decode(JsonObject obj) {
        String id = obj.getString("id");
        String name = obj.getString("name");
        String icon = obj.getString("icon");
        String introduction = obj.getString("introduction");
        String url = obj.getString("url");
        String eventUrl = obj.getString("eventUrl");
        String createBy = obj.getString("createBy");
        Long createAt = obj.getLong("createAt");
        Oauth2Config oauth2Config = Oauth2ConfigCodec.decode(obj.getJsonObject("oauth2Config"));
        Oauth2Authorization oauth2Authorization = Oauth2AuthorizationCodec.decode(obj.getJsonObject("oauth2Authorization"));

        return new CloudConfig().id(id)
                .name(name)
                .icon(icon)
                .introduction(introduction)
                .url(url)
                .eventUrl(eventUrl)
                .createBy(createBy)
                .createAt(createAt)
                .oauth2Config(oauth2Config)
                .oauth2Authorization(oauth2Authorization);
    }

    public static JsonObject encode(CloudConfig item) {
        JsonObject obj = new JsonObject();
        obj.put("id", item.id());

        if (item.name() != null) {
            obj.put("name", item.name());
        }
        if (item.icon() != null) {
            obj.put("icon", item.icon());
        }
        if (item.introduction() != null) {
            obj.put("introduction", item.introduction());
        }
        if (item.url() != null) {
            obj.put("url", item.url());
        }
        if (item.eventUrl() != null) {
            obj.put("eventUrl", item.eventUrl());
        }
        if (item.createBy() != null) {
            obj.put("createBy", item.createBy());
        }
        if (item.createAt() != null) {
            obj.put("createAt", item.createAt());
        }
        if (item.oauth2Config() != null) {
            obj.put("oauth2Config", Oauth2ConfigCodec.encode(item.oauth2Config()));
        }
        if (item.oauth2Authorization() != null) {
            obj.put("oauth2Authorization", Oauth2AuthorizationCodec.encode(item.oauth2Authorization()));
        }

        return obj;
    }


    public static List<CloudConfig> decode(JsonArray array) {
        List<CloudConfig> items = new ArrayList<>();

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

    public static JsonArray encode(List<CloudConfig> items) {
        List<Object> array = new ArrayList<>(items.size());
        for (CloudConfig item : items) {
            array.add(CloudConfigCodec.encode(item));
        }
        return new JsonArray(array);
    }
}
