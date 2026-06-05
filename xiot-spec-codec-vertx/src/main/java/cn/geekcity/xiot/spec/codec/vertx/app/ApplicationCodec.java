package cn.geekcity.xiot.spec.codec.vertx.app;

import cn.geekcity.xiot.spec.codec.vertx.app.authorization.AuthorizationCodec;
import cn.geekcity.xiot.spec.codec.vertx.app.event.EventReceiverCodec;
import cn.geekcity.xiot.spec.app.Application;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class ApplicationCodec {

    private ApplicationCodec() {
    }

    public static List<Application> decode(JsonArray array) {
        List<Application> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static Application decode(JsonObject o) {
        Application app = new Application(
                o.getString("appId", ""),
                o.getString("name", ""),
                o.getString("organization", ""),
                EventReceiverCodec.decode(o.getJsonObject("event", new JsonObject())),
                AuthorizationCodec.decode(o.getJsonObject("authorization", new JsonObject()))
        );

        app.createBy(o.getString("createBy", ""));
        app.createAt(o.getLong("createAt", 0L));
        app.updateAt(o.getLong("updateAt", 0L));

        return app;
    }

    public static JsonObject encode(Application app) {
        JsonObject o = new JsonObject()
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

    public static JsonArray encode(List<Application> list) {
        return new JsonArray(list.stream().map(ApplicationCodec::encode).collect(Collectors.toList()));
    }
}
