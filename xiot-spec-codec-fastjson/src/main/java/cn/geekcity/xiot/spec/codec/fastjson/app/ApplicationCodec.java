package cn.geekcity.xiot.spec.codec.fastjson.app;

import cn.geekcity.xiot.spec.app.Application;
import cn.geekcity.xiot.spec.codec.fastjson.app.authorization.AuthorizationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.app.event.EventReceiverCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class ApplicationCodec {

    private ApplicationCodec() {
    }

    public static List<Application> decode(JSONArray array) {
        List<Application> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static Application decode(JSONObject o) {
        Application app = new Application(
                o.getString("appId"),
                o.getString("name"),
                o.getString("organization"),
                EventReceiverCodec.decode(o.getJSONObject("event")),
                AuthorizationCodec.decode(o.getJSONObject("authorization"))
        );

        app.createBy(o.getString("createBy"));
        app.createAt(FastJsonUtil.getLongWithDefault(o, "createAt", 0L));
        app.updateAt(FastJsonUtil.getLongWithDefault(o, "updateAt", 0L));

        return app;
    }

    public static JSONObject encode(Application app) {
        JSONObject o = new JSONObject()
                .fluentPut("appId", app.appId())
                .fluentPut("name", app.name())
                .fluentPut("organization", app.organization())
                .fluentPut("createBy", app.createBy())
                .fluentPut("createAt", app.createAt());

        if (app.authorization() != null) {
            o.put("authorization", AuthorizationCodec.encode(app.authorization()));
        }

        if (app.eventReceiver() != null) {
            o.put("event", EventReceiverCodec.encode(app.eventReceiver()));
        }

        if (app.createAt() != null) {
            o.put("createAt", app.createAtTime());
        }

        if (app.updateAt() != null) {
            o.put("updateAt", app.updateAtTime());
        }

        return o;
    }

    public static JSONArray encode(List<Application> applications) {
        List<JSONObject> list = new ArrayList<>();

        for (Application application : applications) {
            list.add(ApplicationCodec.encode(application));
        }

        return new JSONArray().fluentAddAll(list);
    }
}
