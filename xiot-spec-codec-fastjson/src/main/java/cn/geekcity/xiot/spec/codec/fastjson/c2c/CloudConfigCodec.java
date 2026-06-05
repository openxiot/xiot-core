package cn.geekcity.xiot.spec.codec.fastjson.c2c;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.c2c.CloudConfig;
import cn.geekcity.xiot.spec.c2c.Oauth2Authorization;
import cn.geekcity.xiot.spec.c2c.Oauth2Config;

import java.util.ArrayList;
import java.util.List;

public class CloudConfigCodec {
    private CloudConfigCodec() {
    }

    public static CloudConfig decode(JSONObject obj) {
        String id = obj.getString("id");
        String name = obj.getString("name");
        String icon = obj.getString("icon");
        String introduction = obj.getString("introduction");
        String url = obj.getString("url");
        String eventUrl = obj.getString("eventUrl");
        String createBy = obj.getString("createBy");
        Long createAt = obj.getLong("createAt");
        Oauth2Config oauth2Config = Oauth2ConfigCodec.decode(obj.getJSONObject("oauth2Config"));
        Oauth2Authorization oauth2Authorization = Oauth2AuthorizationCodec.decode(obj.getJSONObject("oauth2Authorization"));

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

    public static JSONObject encode(CloudConfig item) {
        JSONObject obj = new JSONObject();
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


    public static List<CloudConfig> decode(JSONArray array) {
        List<CloudConfig> items = new ArrayList<>();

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

    public static JSONArray encode(List<CloudConfig> items) {
        List<Object> array = new ArrayList<>(items.size());
        for (CloudConfig item : items) {
            array.add(CloudConfigCodec.encode(item));
        }
        return new JSONArray(array);
    }

}
