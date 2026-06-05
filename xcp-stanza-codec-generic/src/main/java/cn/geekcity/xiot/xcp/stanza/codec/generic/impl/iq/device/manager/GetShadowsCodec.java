package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.generic.shadow.ShadowCodec;
import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetShadows;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

/**
 * @author ouyang
 */
public class GetShadowsCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetShadows.Query q = (GetShadows.Query) query;
        return new JSONObject().put(GetShadows.Query.DEVICES, q.devices());
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetShadows.Result r = (GetShadows.Result) result;

        List<JSONObject> list = new ArrayList<>();
        for (DeviceShadow device : r.devices()) {
            String did = device.did();
            Collection<Shadow> shadows = device.shadows();
            JSONObject o = new JSONObject().put("did", did).put("shadows", ShadowCodec.encode(shadows));
            list.add(o);

        }

        return new JSONObject().put(GetShadows.Result.DEVICES, list);
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        List<String> list = new ArrayList<>();

        JSONArray devices = content.optJSONArray(GetShadows.Query.DEVICES);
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
    public IQResult toResult(String id, JSONObject content) {
        List<DeviceShadow> devices = new ArrayList<>();

        JSONArray array = content.optJSONArray(GetShadows.Result.DEVICES);
        if (array != null) {
            for (Object object : array) {
                if (object instanceof JSONObject) {
                    JSONObject o = (JSONObject) object;
                    String did = o.optString("did", null);
                    JSONArray shadows = o.optJSONArray("shadows");
                    if (did != null && shadows != null) {
                        devices.add(new DeviceShadow(did, ShadowCodec.decode(shadows)));
                    }
                }
            }
        }

        return new GetShadows.Result(id, devices);
    }
}