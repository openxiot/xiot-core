package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.manager;

import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.shadow.ShadowCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.shadow.Shadow;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetShadows;

import java.util.*;

/**
 * @author ouyang
 */
public class GetShadowsCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetShadows.Query q = (GetShadows.Query) query;
        return new JSONObject().fluentPut(GetShadows.Query.DEVICES, q.devices());
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetShadows.Result r = (GetShadows.Result) result;

        List<JSONObject> list = new ArrayList<>();
        for (DeviceShadow device : r.devices()) {
            String did = device.did();
            Collection<Shadow> shadows = device.shadows();
            JSONObject o = new JSONObject().fluentPut("did", did).fluentPut("shadows", ShadowCodec.encode(shadows));
            list.add(o);
        }

        return new JSONObject().fluentPut(GetShadows.Result.DEVICES, list);
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        List<String> list = new ArrayList<>();

        JSONArray devices = FastJsonUtil.getArrayWithDefault(content, GetShadows.Query.DEVICES, null);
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

        JSONArray array = FastJsonUtil.getArrayWithDefault(content, GetShadows.Result.DEVICES, null);
        if (array != null) {
            for (Object object : array) {
                JSONObject item;
                if (object instanceof JSONObject) {
                    item = (JSONObject) object;
                } else {
                    item = (JSONObject) JSONObject.toJSON(object);
                }

                String did = FastJsonUtil.getStringWithDefault(item, "did", null);

                JSONArray shadows = FastJsonUtil.getArrayWithDefault(item, "shadows", null);
                if (did != null && shadows != null) {
                    devices.add(new DeviceShadow(did, ShadowCodec.decode(shadows)));
                }
            }
        }

        return new GetShadows.Result(id, devices);
    }
}