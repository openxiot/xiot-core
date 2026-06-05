package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.device.manager;

import cn.geekcity.xiot.spec.codec.fastjson.shadow.DeviceShadowCodec;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.device.manager.GetShadow;
import com.alibaba.fastjson.JSONObject;

public class GetShadowCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        GetShadow.Query q = (GetShadow.Query) query;
        return new JSONObject().fluentPut(GetShadow.Query.DID, q.did());
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetShadow.Result r = (GetShadow.Result) result;
        return new JSONObject().fluentPut(GetShadow.Result.DEVICE, DeviceShadowCodec.encode(r.device()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        String did = content.getString(GetShadow.Query.DID);
        return new GetShadow.Query(id, did);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONObject object = content.getJSONObject(GetShadow.Result.DEVICE);
        return new GetShadow.Result(id, DeviceShadowCodec.decode(object));
    }
}