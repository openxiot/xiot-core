package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.iq.owner.notify;

import cn.geekcity.xiot.spec.codec.fastjson.ownership.DeviceOwnerCodec;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.IqCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.owner.notify.OwnershipTaken;
import com.alibaba.fastjson.JSONObject;

public class OwnershipTakenCodec implements IqCodec {

    @Override
    public JSONObject encode(IQQuery query) {
        OwnershipTaken.Query q = (OwnershipTaken.Query) query;
        return new JSONObject()
                .fluentPut(OwnershipTaken.Query.OWNER, DeviceOwnerCodec.encode(q.owner()));
    }

    @Override
    public JSONObject encode(IQResult result) {
        return null;
    }

    @Override
    public IQQuery toQuery(String id, JSONObject content) {
        JSONObject owner = content.getJSONObject(OwnershipTaken.Query.OWNER);
        return new OwnershipTaken.Query(id, DeviceOwnerCodec.decode(owner));
    }

    @Override
    public IQResult toResult(String id, JSONObject content) {
        return new OwnershipTaken.Result(id);
    }
}