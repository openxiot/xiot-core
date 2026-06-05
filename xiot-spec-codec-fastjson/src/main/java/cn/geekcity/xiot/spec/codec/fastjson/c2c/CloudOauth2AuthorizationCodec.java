package cn.geekcity.xiot.spec.codec.fastjson.c2c;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.c2c.CloudOauth2Authorization;
import cn.geekcity.xiot.spec.c2c.Oauth2Authorization;

import java.util.ArrayList;
import java.util.List;

public class CloudOauth2AuthorizationCodec {

    private CloudOauth2AuthorizationCodec() {
    }

    public static CloudOauth2Authorization decode(JSONObject obj) {
        String cloudId = obj.getString("cloudId");
        Oauth2Authorization oauth2Authorization = Oauth2AuthorizationCodec.decode(obj.getJSONObject("oauth2Authorization"));
        return new CloudOauth2Authorization()
                .cloudId(cloudId)
                .oauth2Authorization(oauth2Authorization)
                ;
    }

    public static JSONObject encode(CloudOauth2Authorization item) {
        JSONObject obj = new JSONObject();
        obj.put("cloudId", item.cloudId());
        if (item.oauth2Authorization() != null) {
            obj.put("oauth2Authorization", Oauth2AuthorizationCodec.encode(item.oauth2Authorization()));
        }
        return obj;
    }


    public static List<CloudOauth2Authorization> decode(JSONArray array) {
        List<CloudOauth2Authorization> items = new ArrayList<>();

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

    public static JSONArray encode(List<CloudOauth2Authorization> items) {
        List<Object> array = new ArrayList<>(items.size());
        for (CloudOauth2Authorization item : items) {
            array.add(CloudOauth2AuthorizationCodec.encode(item));
        }
        return new JSONArray(array);
    }
}
