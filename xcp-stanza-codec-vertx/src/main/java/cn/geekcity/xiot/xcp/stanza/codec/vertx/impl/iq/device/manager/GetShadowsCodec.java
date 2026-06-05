package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.vertx.shadow.ShadowCodec;
import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetShadows;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.*;

/**
 * @author ouyang
 */
public class GetShadowsCodec implements IqCodec {

    @Override
    public JsonObject encode(IQQuery query) {
        GetShadows.Query q = (GetShadows.Query) query;
        return new JsonObject().put(GetShadows.Query.DEVICES, q.devices());
    }

    @Override
    public JsonObject encode(IQResult result) {
        GetShadows.Result r = (GetShadows.Result) result;

        List<JsonObject> list = new ArrayList<>();
        for (DeviceShadow device : r.devices()) {
            String did = device.did();
            Collection<Shadow> shadows = device.shadows();
            JsonObject o = new JsonObject().put("did", did).put("shadows", ShadowCodec.encode(shadows));
            list.add(o);
        }

        return new JsonObject().put(GetShadows.Result.DEVICES, list);
    }

    @Override
    public IQQuery toQuery(String id, JsonObject content) {
        List<String> list = new ArrayList<>();

        JsonArray devices = content.getJsonArray(GetShadows.Query.DEVICES, null);
        if (devices != null) {
            for (Object device : devices) {
                if (device instanceof String) {
                    list.add((String)device);
                }
            }
        }

        return new GetShadows.Query(id, list);
    }

    @Override
    public IQResult toResult(String id, JsonObject content) {
        List<DeviceShadow> devices = new ArrayList<>();

        JsonArray array = content.getJsonArray(GetShadows.Result.DEVICES, null);
        if (array != null) {
            for (Object object : array) {
                if (object instanceof JsonObject) {
                    JsonObject o = (JsonObject) object;
                    String did = o.getString("did", null);
                    JsonArray shadows = o.getJsonArray("shadows", null);
                    if (did != null && shadows != null) {
                        devices.add(new DeviceShadow(did, ShadowCodec.decode(shadows)));
                    }
                }
            }
        }

        return new GetShadows.Result(id, devices);
    }
}