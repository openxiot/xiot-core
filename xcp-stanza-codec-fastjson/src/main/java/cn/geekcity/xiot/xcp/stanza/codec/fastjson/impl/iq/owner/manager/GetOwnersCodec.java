package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.owner.manager;

import cn.geekcity.xiot.spec.codec.fastjson.ownership.DeviceOwnerCodec;
import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.manager.GetOwners;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.List;

public class GetOwnersCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        return null;
    }

    @Override
    public JSONObject encode(IQResult result) {
        GetOwners.Result r = (GetOwners.Result) result;
        return new JSONObject()
                .fluentPut(GetOwners.Result.OWNERS, DeviceOwnerCodec.encode(r.owners()));
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        return new GetOwners.Query(id);
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        JSONArray array = content.getJSONArray(GetOwners.Result.OWNERS);
        List<DeviceOwner> owners = DeviceOwnerCodec.decode(array);
        return new GetOwners.Result(id, owners);
    }
}