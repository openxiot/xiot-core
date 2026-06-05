package cn.geekcity.xiot.spec.codec.generic.app;

import cn.geekcity.xiot.spec.app.Application;
import cn.geekcity.xiot.spec.codec.generic.app.authorization.AuthorizationCodec;
import cn.geekcity.xiot.spec.codec.generic.app.event.EventReceiverCodec;
import org.json.JSONArray;
import org.json.JSONObject;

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
                o.optString("appId", ""),
                o.optString("name", ""),
                o.optString("organization", ""),
                EventReceiverCodec.decode(o.optJSONObject("event")),
                AuthorizationCodec.decode(o.optJSONObject("authorization"))
        );

        app.createBy(o.optString("createBy", ""));
        app.createAt(o.optLong("createAt", 0L));
        app.updateAt(o.optLong("updateAt", 0L));

        return app;
    }

    public static JSONObject encode(Application app) {
        JSONObject o = new JSONObject()
                .put("appId", app.appId())
                .put("name", app.name())
                .put("organization", app.organization())
                .put("createBy", app.createBy());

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

        return new JSONArray(list);
    }
}
